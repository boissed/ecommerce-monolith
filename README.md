# E-Commerce Modular Monolith

A **Modular Monolith** application demonstrating **Domain-Driven Design (DDD)** and **Test-Driven Development (TDD)**, organized by decoupled bounded contexts using **Spring Boot 3**, **Spring Data JPA**, and **Oracle Database**.

---

## Tech Stack
- **Java 17**
- **Spring Boot 3.x** (`spring-boot-starter-web`, `spring-boot-starter-validation`)
- **Spring Data JPA / Hibernate**
- **Oracle Database** (`ojdbc11`)
- **Lombok**
- **JUnit 5 & AssertJ**

---

## Architectural Principles & Design

1. **Modular Monolith by Bounded Contexts:**
   - Single deployable artifact structured into explicit, decoupled bounded contexts (`order`, `product`, `customer`, `inventory`, `shipping`, and `shared`).
   - Cross-context communication is orchestrated via application services and in-memory domain events rather than direct repository access across boundaries.

2. **In-Memory Domain Events & Eventual Consistency:**
   - Asynchronous and transactional event publishing using Spring's `ApplicationEventPublisher` and `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`.
   - Keeps contexts decoupled within the same JVM while guaranteeing that domain events (e.g., `OrderConfirmedEvent`, `OrderCancelledEvent`) fire only after successful database commits.

3. **Layered DDD Architecture per Context:**
   - `domain`: Contains Aggregate Roots, Entities, Value Objects, Domain Exceptions, and Domain Events. Free from framework dependencies.
   - `application`: Use case orchestration, command/query handlers, transaction boundaries, and event dispatching.
   - `infrastructure`: Spring Data JPA repositories, database entity mapping, and adapter implementations.
   - `api`: REST controllers and request/response DTOs.
   - `shared`: Generic kernel containing reusable domain building blocks (e.g., `Money`, `Quantity`, base IDs).

4. **Idempotency & Lifecycle Invariants:**
   - Domain operations enforce business invariants and state transitions (e.g., pending order confirmation and cancellation).
   - Idempotent execution paths for terminal and retry operations to ensure safe retries without redundant domain events.

---

## Bounded Contexts & Database Mapping

The domain model maps to the Oracle `CO` (Customer Orders) sample schema:

| Bounded Context | Oracle Database Tables | Primary Responsibilities |
|---|---|---|
| **Order** | `ORDERS`, `ORDER_ITEMS` | Order lifecycle (Pending, Confirmed, Cancelled), totals calculation, checkout processing |
| **Product** | `PRODUCTS` | Catalog items, product pricing, and product details |
| **Customer** | `CUSTOMERS` | Customer accounts, authentication context, and ownership |
| **Inventory** | `INVENTORY`, `STORES` | Stock levels, reservations, and multi-store warehouse distribution |
| **Shipping** | `SHIPMENTS` | Fulfillment, shipping tracking, and delivery status |
| **Shared** | *N/A (Kernel)* | Common value objects (`Money`, `Quantity`, IDs) and shared abstractions |

---

## Project Structure

```text
ecommerce-ddd-monolith/
├── src/
│   ├── main/
│   │   ├── java/com/ecommerce/
│   │   │   ├── EcommerceDddMonolithApplication.java
│   │   │   │
│   │   │   ├── order/                  # Order Bounded Context
│   │   │   │   ├── domain/             # Aggregates, Value Objects, Events
│   │   │   │   ├── application/        # Commands, Queries, Application Services
│   │   │   │   ├── infrastructure/     # Spring Data JPA Repositories & Adapters
│   │   │   │   └── api/                # REST Controllers & DTOs
│   │   │   │
│   │   │   ├── product/                # Product Catalog Bounded Context
│   │   │   ├── customer/               # Customer Bounded Context
│   │   │   ├── inventory/              # Inventory Bounded Context
│   │   │   ├── shipping/               # Shipping Bounded Context
│   │   │   └── shared/                 # Shared Kernel (Value Objects, Base IDs)
│   │   │
│   │   └── resources/
│   │       └── application.properties  # App & Oracle DB Configuration
│   │
│   └── test/
│       └── java/com/ecommerce/         # Unit and Integration Tests (TDD)
│
├── docs/                               # Business rules, use cases & architecture ADRs
│   ├── order-business-rules.md
│   ├── order-use-cases.md
│   └── project-setup-chat.md
│
└── pom.xml
```

---

## Configuration Reference

Configure the Oracle database connection and runtime properties in `src/main/resources/application.properties` (or copy from `application.properties.example`):

| Property | Default / Example Value | Description |
|---|---|---|
| `spring.application.name` | `ecommerce-monolith` | Spring Boot application name |
| `server.port` | `8080` | Application HTTP port |
| `spring.datasource.url` | `jdbc:oracle:thin:@localhost:1521/FREEPDB1` | JDBC URL for Oracle database connection |
| `spring.datasource.username` | `CO` | Oracle schema username |
| `spring.datasource.password` | `co` | Oracle schema password |
| `spring.datasource.driver-class-name` | `oracle.jdbc.OracleDriver` | JDBC driver class name |
| `spring.jpa.database-platform` | `org.hibernate.dialect.OracleDialect` | Hibernate dialect for Oracle |
| `spring.jpa.hibernate.ddl-auto` | `validate` | Hibernate schema validation mode |
| `spring.jpa.show-sql` | `true` | Enables SQL statement output in console |
| `spring.jpa.properties.hibernate.format_sql` | `true` | Formats generated SQL logs |
| `logging.level.org.hibernate.SQL` | `DEBUG` | Logs SQL queries |
| `logging.level.org.hibernate.type.descriptor.sql.BasicBinder` | `TRACE` | Logs SQL bind parameter values |

---

## Example Configuration

Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties`:

```properties
# Application Name
spring.application.name=ecommerce-monolith

# Server Configuration
server.port=8080

# Oracle Database Configuration
spring.datasource.url=jdbc:oracle:thin:@localhost:1521/FREEPDB1
spring.datasource.username=CO
spring.datasource.password=co
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver

# JPA/Hibernate Configuration
spring.jpa.database-platform=org.hibernate.dialect.OracleDialect
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Logging
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```
---

## Building and Testing

### Run Tests
To run domain and application unit tests:
``` bash 
mvn test
```

## Running the Application

### Start the Application
To start the application, run the following command:
``` bash 
mvn spring-boot:run
```

### Build Application
To compile and package the modular monolith into an executable JAR:
``` bash
bash mvn clean package
```


### Run Application
To start the Spring Boot application:
``` bash 
mvn spring-boot:run
```
---

## Documentation Links
- [Order Domain Business Rules](docs/order-business-rules.md)
- [Order Application Use Cases](docs/order-use-cases.md)