# E-Commerce Modular Monolith

[![Java 17](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white)](https://spring.io/projects/spring-data-jpa)
[![Oracle Database](https://img.shields.io/badge/Oracle_Database-23c_/_21c-F80000?style=for-the-badge&logo=oracle&logoColor=white)](https://www.oracle.com/database/)
[![Tests](https://img.shields.io/badge/Tests-339%20Passed%20(100%25%20Green)-25A162?style=for-the-badge&logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![AssertJ](https://img.shields.io/badge/AssertJ-Fluent_Assertions-blue?style=for-the-badge)](https://assertj.github.io/doc/)
[![Mockito](https://img.shields.io/badge/Mockito-Mocking_Framework-C8252C?style=for-the-badge)](https://site.mockito.org/)
[![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ_IDEA-IDE-000000?style=for-the-badge&logo=intellij-idea&logoColor=white)](https://www.jetbrains.com/idea/)
[![Lombok](https://img.shields.io/badge/Lombok-Boilerplate_Reduction-bc2121?style=for-the-badge)](https://projectlombok.org/)

An enterprise-grade **Modular Monolith** e-commerce backend built with **Java 17**, **Spring Boot 4.x**, and **Oracle Database**. The project demonstrates strict adherence to **Domain-Driven Design (DDD)**, **Clean / Hexagonal Architecture**, and **100% Test-Driven Development (TDD)** with asynchronous domain event choreography.

---

## Table of Contents

- [Executive Summary & Highlights](#executive-summary--highlights)
- [Architectural Design](#architectural-design)
  - [Modular Monolith Architecture](#modular-monolith-architecture)
  - [Hexagonal (Ports & Adapters) Structure per Context](#hexagonal-ports--adapters-structure-per-context)
  - [Cross-Context Event Choreography](#cross-context-event-choreography)
- [Bounded Contexts & Database Mapping](#bounded-contexts--database-mapping)
- [Project Directory Structure](#project-directory-structure)
- [Master Documentation Index (21 Guides)](#master-documentation-index-21-guides)
- [Technical Stack & Tooling](#technical-stack--tooling)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Configuration](#configuration)
  - [Build & Run](#build--run)
  - [Running the Test Suite](#running-the-test-suite)

---

## Executive Summary & Highlights

- **5 Bounded Contexts:** Fully encapsulated domain modules for `Customer`, `Product`, `Order`, `Inventory`, and `Shipping` plus a `Shared Kernel`.
- **Pure Domain Encapsulation:** Domain models contain zero framework dependencies. All business rules and state transition invariants are enforced directly within aggregate roots and value objects.
- **Asynchronous Domain Event Choreography:** Contexts communicate across transactional boundaries via Spring's `ApplicationEventPublisher` and `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`.
- **Relational Integrity on Oracle Schema:** Mapped to the Oracle `CO` (Customer Orders) schema with transactional consistency, pessimistic row-level locking for inventory allocation, and BLOB/JSON type handling.
- **339 Automated Green Tests (100% TDD):** Full test pyramid coverage spanning pure domain invariants, application service use cases, `@DataJpaTest` persistence integration, `@WebMvcTest` API slices, and cross-context choreography.
- **Modern Developer Tooling:** Developed and tested using IntelliJ IDEA (Maven tool window, Database tool window, in-editor test runners) and AI Assistant for iterative TDD implementation and comprehensive architecture documentation.

---

## Architectural Design

### Modular Monolith Architecture

```mermaid
graph TB
    subgraph Client["API & Consumers"]
        REST[REST Clients / OpenAPI]
    end

    subgraph ModularMonolith["E-Commerce Modular Monolith"]
        subgraph CustomerBC["Customer Context"]
            CustAPI[API] --> CustApp[Application] --> CustDom[Domain]
            CustInfra[Infrastructure] -. implements .-> CustDom
        end

        subgraph ProductBC["Product Context"]
            ProdAPI[API] --> ProdApp[Application] --> ProdDom[Domain]
            ProdInfra[Infrastructure] -. implements .-> ProdDom
        end

        subgraph OrderBC["Order Context"]
            OrderAPI[API] --> OrderApp[Application] --> OrderDom[Domain]
            OrderInfra[Infrastructure] -. implements .-> OrderDom
        end

        subgraph InventoryBC["Inventory Context"]
            InvAPI[API] --> InvApp[Application] --> InvDom[Domain]
            InvInfra[Infrastructure] -. implements .-> InvDom
        end

        subgraph ShippingBC["Shipping Context"]
            ShipAPI[API] --> ShipApp[Application] --> ShipDom[Domain]
            ShipInfra[Infrastructure] -. implements .-> ShipDom
        end

        subgraph SharedKernel["Shared Kernel"]
            direction TB
            SharedDom["domain: Money, Quantity, CustomerId, ProductId, DomainEvent"]
            SharedAPI["api: GlobalExceptionHandler"]
        end

        CustomerBC -. uses .-> SharedKernel
        ProductBC -. uses .-> SharedKernel
        OrderBC -. uses .-> SharedKernel
        InventoryBC -. uses .-> SharedKernel
        ShippingBC -. uses .-> SharedKernel
    end

    REST --> CustAPI
    REST --> ProdAPI
    REST --> OrderAPI
    REST --> InvAPI
    REST --> ShipAPI
```

---

### Hexagonal (Ports & Adapters) Structure per Context

Each Bounded Context strictly separates concerns into 4 decoupled layers:

1. **Domain Layer (`domain`):** Pure Java. Contains Aggregate Roots, Entities, Value Objects, Domain Events, Domain Exceptions, and Outbound Repository Interfaces (Ports).
2. **Application Layer (`application`):** Use case orchestration, Application Services, Inbound Command/Query DTOs, Application Contracts, and Transaction Boundaries (`@Transactional`).
3. **Infrastructure Layer (`infrastructure`):** Outbound Port Adapters, Spring Data JPA Repositories, JPA Entities, Mappers, BLOB/JSON Converters, and Event Listeners (`@TransactionalEventListener`).
4. **API Layer (`api`):** Inbound Adapters, Spring REST Controllers, Request/Response DTOs, Jakarta Validation, and RFC 7807 `ProblemDetail` Global Exception Handling.

---

### Cross-Context Event Choreography

Cross-boundary side effects are choreographed asynchronously after database transactions commit:

```mermaid
sequenceDiagram
    autonumber
    actor Customer as Client / Customer
    participant OrderAPI as Order API
    participant OrderApp as Order Application
    participant OrderDB as Oracle DB (ORDERS)
    participant SpringBus as Spring Event Bus
    participant InvListener as Inventory Event Listener
    participant InvApp as Inventory Application
    participant ShipListener as Shipping Event Listener
    participant ShipApp as Shipping Application

    Customer->>OrderAPI: POST /api/orders/{id}/confirm
    OrderAPI->>OrderApp: confirmOrder(ConfirmOrderCommand)
    OrderApp->>OrderDB: Update status to PAID / CONFIRMED
    OrderApp->>SpringBus: Publish OrderConfirmedEvent
    Note over OrderApp,OrderDB: Transaction Commits (AFTER_COMMIT)
    
    par Inventory Context Stock Reduction
        SpringBus-->>InvListener: onOrderConfirmed(OrderConfirmedEvent)
        InvListener->>InvApp: reduceStock(ReduceStockCommand)
        InvApp->>OrderDB: Pessimistic Lock & Decrement INVENTORY
    and Shipping Context Shipment Initialization
        SpringBus-->>ShipListener: onOrderConfirmed(OrderConfirmedEvent)
        ShipListener->>ShipApp: createShipment(CreateShipmentCommand)
        ShipApp->>OrderDB: Insert SHIPMENTS record (CREATED)
    end
```

---

## Bounded Contexts & Database Mapping

The application maps domain aggregates to the standard Oracle `CO` (Customer Orders) relational schema:

| Bounded Context | Oracle DB Table(s) | Primary Responsibilities |
| :--- | :--- | :--- |
| **`customer`** | `CUSTOMERS` | Customer registration, unique email invariants, profile updates, and customer identity. |
| **`product`** | `PRODUCTS` | Catalog items, `Money` pricing, JSON details specifications, and BLOB image metadata. |
| **`order`** | `ORDERS`, `ORDER_ITEMS` | Order lifecycle (`PENDING`, `CONFIRMED`, `CANCELLED`), line items, total calculations, idempotent transitions. |
| **`inventory`** | `STORES`, `INVENTORY` | Store management (logos, coordinates), multi-store stock tracking, pessimistic lock allocation/replenishment. |
| **`shipping`** | `SHIPMENTS` | Delivery tracking lifecycle (`CREATED` &rarr; `SHIPPED` &rarr; `IN_TRANSIT` &rarr; `DELIVERED`), carrier address validation. |
| **`shared`** | *N/A (Kernel)* | Generic Domain Building Blocks (`DomainEvent`, `CustomerId`, `Money`, `ProductId`, `Quantity`) and cross-cutting `GlobalExceptionHandler`. |

---

## Project Directory Structure

```text
ecommerce-monolith/
├── src/
│   ├── main/
│   │   ├── java/com/ecommerce/
│   │   │   ├── EcommerceDddMonolithApplication.java
│   │   │   │
│   │   │   ├── customer/                      # Customer Bounded Context
│   │   │   │   ├── domain/                    # Aggregate Roots, Value Objects, Port Interfaces
│   │   │   │   ├── application/               # Application Services, Commands, Queries, DTOs
│   │   │   │   ├── infrastructure/            # JPA Entities, Spring Data Repositories, Adapters
│   │   │   │   └── api/                       # REST Controllers, Request/Response Payloads
│   │   │   │
│   │   │   ├── product/                       # Product Catalog Bounded Context
│   │   │   │   ├── domain/                    # Product Aggregate, Money VO, Details, Image VO
│   │   │   │   ├── application/               # Product Application Service, Catalog Use Cases
│   │   │   │   ├── infrastructure/            # JPA Entities, BLOB Mappers, JSON Converters
│   │   │   │   └── api/                       # Product REST Endpoints, Multipart Uploads
│   │   │   │
│   │   │   ├── order/                         # Order Management Bounded Context
│   │   │   │   ├── domain/                    # Order Aggregate, OrderItem Entity, Domain Events
│   │   │   │   ├── application/               # Order Application Service, Checkout Orchestration
│   │   │   │   ├── infrastructure/            # Order JPA Entities, Spring Data Repositories
│   │   │   │   └── api/                       # Order REST Endpoints, RFC 7807 Exception Advice
│   │   │   │
│   │   │   ├── inventory/                     # Inventory & Store Bounded Context
│   │   │   │   ├── domain/                    # Store Aggregate, Inventory Aggregate, Domain Events
│   │   │   │   ├── application/               # Store & Stock Application Services
│   │   │   │   ├── infrastructure/            # Pessimistic Locking Repositories, Event Listeners
│   │   │   │   └── api/                       # Store & Inventory REST Controllers
│   │   │   │
│   │   │   ├── shipping/                      # Shipping & Fulfillment Bounded Context
│   │   │   │   ├── domain/                    # Shipment Aggregate, Status Lifecycles, Events
│   │   │   │   ├── application/               # Shipment Application Service, Tracking Use Cases
│   │   │   │   ├── infrastructure/            # Shipment JPA Repositories, Messaging Listeners
│   │   │   │   └── api/                       # Shipment REST Controllers, Status Endpoints
│   │   │   │
│   │   │   └── shared/                        # Shared Kernel
│   │   │       ├── api/                       # GlobalExceptionHandler
│   │   │       └── domain/                    # DomainEvent, CustomerId, Money, ProductId, Quantity
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       └── application.properties.example
│   └── test/
│       └── java/com/ecommerce/                # 100% Green Unit, Slice & Integration Test Suite
│
├── docs/                                      # Complete Architecture & Layer Specifications
│   ├── architecture/
│   │   └── domain-events-choreography.md
│   └── domain/
│       ├── customer/
│       │   ├── customer-domain.md
│       │   ├── customer-application.md
│       │   ├── customer-infrastructure.md
│       │   └── customer-api.md
│       ├── product/
│       │   ├── product-domain.md
│       │   ├── product-application.md
│       │   ├── product-infrastructure.md
│       │   └── product-api.md
│       ├── order/
│       │   ├── order-domain.md
│       │   ├── order-application.md
│       │   ├── order-infrastructure.md
│       │   └── order-api.md
│       ├── inventory/
│       │   ├── inventory-domain.md
│       │   ├── inventory-application.md
│       │   ├── inventory-infrastructure.md
│       │   └── inventory-api.md
│       └── shipping/
│           ├── shipping-domain.md
│           ├── shipping-application.md
│           ├── shipping-infrastructure.md
│           └── shipping-api.md
└── pom.xml
```
---

## Master Documentation Index (21 Guides)

Every layer and cross-cutting workflow is thoroughly documented with business rules, schemas, contracts, and test plans:

### 1. Customer Bounded Context
- [Customer Domain Rules](docs/domain/customer/customer-domain.md) &mdash; *Aggregate invariants, EmailAddress validation, and entity identity.*
- [Customer Application Layer](docs/domain/customer/customer-application.md) &mdash; *Use cases, commands, queries, and duplicate email prevention.*
- [Customer Infrastructure Layer](docs/domain/customer/customer-infrastructure.md) &mdash; *Oracle `CUSTOMERS` table mapping, JPA entities, and repository adapters.*
- [Customer API Layer](docs/domain/customer/customer-api.md) &mdash; *REST endpoints (`/api/customers`), request validation, and RFC 7807 responses.*

### 2. Product Catalog Bounded Context
- [Product Domain Rules](docs/domain/product/product-domain.md) &mdash; *Product aggregate, Money value objects, JSON specification invariants, and images.*
- [Product Application Layer](docs/domain/product/product-application.md) &mdash; *Catalog management use cases and cross-context bulk lookup contracts.*
- [Product Infrastructure Layer](docs/domain/product/product-infrastructure.md) &mdash; *Oracle `PRODUCTS` table mapping, BLOB storage, and JSON converters.*
- [Product API Layer](docs/domain/product/product-api.md) &mdash; *REST endpoints (`/api/products`), multipart image uploads, and price update contracts.*

### 3. Order Management Bounded Context
- [Order Domain Rules](docs/domain/order/order-domain.md) &mdash; *Order aggregate lifecycle, line item calculations, and state transition idempotency.*
- [Order Application Layer](docs/domain/order/order-application.md) &mdash; *Checkout use cases, authorization, event dispatching, and pricing integration.*
- [Order Infrastructure Layer](docs/domain/order/order-infrastructure.md) &mdash; *Oracle `ORDERS` / `ORDER_ITEMS` schema mapping, cascade persistence, and pagination.*
- [Order API Layer](docs/domain/order/order-api.md) &mdash; *REST endpoints (`/api/orders`), order placement, cancel/confirm actions, and query endpoints.*

### 4. Inventory & Store Bounded Context
- [Inventory Domain Rules](docs/domain/inventory/inventory-domain.md) &mdash; *Store invariants (addresses, coordinates), Inventory aggregate, and stock rules.*
- [Inventory Application Layer](docs/domain/inventory/inventory-application.md) &mdash; *Store lifecycle, stock initialization, replenishment, and reduction services.*
- [Inventory Infrastructure Layer](docs/domain/inventory/inventory-infrastructure.md) &mdash; *Oracle `STORES` / `INVENTORY` mapping, BLOB logos, and pessimistic locking.*
- [Inventory API Layer](docs/domain/inventory/inventory-api.md) &mdash; *REST endpoints (`/api/stores`, `/api/inventory`), logo upload/download, and stock availability.*

### 5. Shipping & Fulfillment Bounded Context
- [Shipping Domain Rules](docs/domain/shipping/shipping-domain.md) &mdash; *Shipment aggregate, delivery address invariants, and forward status lifecycle.*
- [Shipping Application Layer](docs/domain/shipping/shipping-application.md) &mdash; *Shipment creation, dispatch tracking, delivery progression, and query handlers.*
- [Shipping Infrastructure Layer](docs/domain/shipping/shipping-infrastructure.md) &mdash; *Oracle `SHIPMENTS` mapping, enum-to-column constraints, and store/customer queries.*
- [Shipping API Layer](docs/domain/shipping/shipping-api.md) &mdash; *REST endpoints (`/api/shipments`), state transition actions, and query endpoints.*

### 6. Cross-Context Architecture
- [Domain Events Choreography](docs/architecture/domain-events-choreography.md) &mdash; *Cross-context event publisher/listener contracts and choreography flow.*

---

## Technical Stack & Tooling

| Component | Technology / Library | Description |
| :--- | :--- | :--- |
| **Language** | Java 17 | LTS release utilizing Records, Pattern Matching, and Sealed Types |
| **Framework** | Spring Boot 4.x | Core framework (`webmvc`, `validation`, `data-jpa`) |
| **Persistence** | Hibernate / JPA | Object-Relational Mapping & Attribute Converters |
| **Database** | Oracle Database (23c / 21c Free) | Relational engine using `ojdbc11` driver and `CO` schema |
| **Event Bus** | Spring Application Events | In-process transactional event bus (`@TransactionalEventListener`) |
| **Validation** | Jakarta Validation 3.x | Input constraint annotations (`@Valid`, `@NotBlank`, etc.) |
| **Productivity** | Project Lombok | Boilerplate elimination for DTOs and internal constructors |
| **Testing** | JUnit 5, AssertJ, Mockito | 100% green test pyramid (Unit, WebMvc slices, DataJpa slices) |
| **IDE & Tooling** | IntelliJ IDEA | Compilation, test runners, database tool window, and AI Assistant |

---

## Getting Started

### Prerequisites
- **JDK 17+** installed and configured (`JAVA_HOME`)
- **Apache Maven 3.8+**
- **Oracle Database instance** (e.g., Oracle Free `FREEPDB1` via Docker or local installation)
- **IntelliJ IDEA** (Recommended) or any modern Java IDE

### Configuration

Copy the sample environment properties file:
```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Verify your Oracle connection parameters in `src/main/resources/application.properties`:
```properties
spring.application.name=ecommerce-monolith
server.port=8080

# Oracle Datasource
spring.datasource.url=jdbc:oracle:thin:@localhost:1521/FREEPDB1
spring.datasource.username=CO
spring.datasource.password=co
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver

# JPA & Hibernate Settings
spring.jpa.database-platform=org.hibernate.dialect.OracleDialect
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### Build & Test Workflow

#### 1. In IntelliJ IDEA (Recommended)
- **Run the Complete Test Suite:** Open the Maven Tool Window (`View` -> `Tool Windows` -> `Maven`), expand `Lifecycle`, select both `clean` and `test` goals (Ctrl/Cmd+click), and click the green **Run Maven Build (▶)** icon at the top of the Maven window.
- **Run a Specific Test Class:** Right-click any test class in the Project explorer (e.g., `ShipmentApplicationServiceTest`) and select **Run 'ShipmentApplicationServiceTest'**.
- **Run an Individual Test Case:** Click the green **Run (▶)** gutter icon directly next to any `@Test` method inside the editor window.

#### 2. Via Maven CLI
To execute all Unit, Domain Invariant, Application Service, Repository Slice (`@DataJpaTest`), and Controller Slice (`@WebMvcTest`) tests:
```bash
mvn clean test
```

To compile and package the modular monolith executable JAR:
```bash
mvn clean package
```