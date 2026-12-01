# Shipping Infrastructure Layer - Persistence & Adapter Specifications

**Bounded Context:** Shipping  
**Layer:** Infrastructure (`com.ecommerce.shipping.infrastructure`)

---

## Overview

The Shipping Infrastructure Layer provides persistence implementations for the Shipping bounded context. It maps the `Shipment` aggregate root to the Oracle `SHIPMENTS` database table via JPA and implements the outbound domain port `ShipmentRepository`.

---

## Database Schema & JPA Entity Mapping

### `SHIPMENTS` Table

| Column Name | DB Type | JPA Field | JPA Annotations | Nullable | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `SHIPMENT_ID` | `NUMBER` | `Long id` | `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column(name = "SHIPMENT_ID")` | PK | Primary Key |
| `STORE_ID` | `NUMBER` | `Long storeId` | `@Column(name = "STORE_ID", nullable = false)` | NO | Fulfillment store ID |
| `CUSTOMER_ID` | `NUMBER` | `Long customerId` | `@Column(name = "CUSTOMER_ID", nullable = false)` | NO | Recipient customer ID |
| `DELIVERY_ADDRESS` | `VARCHAR2(512)` | `String deliveryAddress` | `@Column(name = "DELIVERY_ADDRESS", length = 512, nullable = false)` | NO | Physical delivery address |
| `SHIPMENT_STATUS` | `VARCHAR2(100)` | `String status` / `ShipmentStatus` | `@Column(name = "SHIPMENT_STATUS", length = 100, nullable = false)` | NO | Enum string mapping (`CREATED`, `SHIPPED`, `IN-TRANSIT`, `DELIVERED` / `IN_TRANSIT`) |

*Schema Check Constraint:* `SHIPMENT_STATUS IN ('CREATED', 'SHIPPED', 'IN-TRANSIT', 'DELIVERED')` (handled via mapping/conversion between domain `IN_TRANSIT` and DB `'IN-TRANSIT'`).

---

## Components

### 1. JPA Entity
- `ShipmentJpaEntity`: JPA entity mapped to table `SHIPMENTS`.

### 2. Spring Data Repository
- `SpringDataShipmentRepository`: Extends `JpaRepository<ShipmentJpaEntity, Long>`.
  - `List<ShipmentJpaEntity> findByStoreId(Long storeId)`
  - `List<ShipmentJpaEntity> findByCustomerId(Long customerId)`
  - `List<ShipmentJpaEntity> findByStatus(String status)`

### 3. Outbound Port Adapter
- `ShipmentRepositoryImpl`: Implements `com.ecommerce.shipping.domain.ShipmentRepository`.
  - Converts domain `Shipment` <-> `ShipmentJpaEntity`.
  - Handles string/enum status conversion for database compatibility.

---

## Infrastructure Specifications & Business Rules

### Category 1: Infrastructure Persistence & Mapping

#### Rule 1.1: Save and Reconstitute Shipment
**As an** application service  
**I want to** persist a new or updated `Shipment` aggregate and retrieve it by `ShipmentId`  
**So that** shipment state is accurately stored in the Oracle database

- ✅ Persists a new `Shipment` aggregate and populates generated `ShipmentId`
- ✅ Updates an existing `Shipment` aggregate upon subsequent save calls
- ✅ Reconstitutes domain `Shipment` aggregate from `ShipmentJpaEntity` via `Shipment.reconstitute(...)`
- ✅ Returns `Optional.empty()` when `findById` does not find a match

**Tests:**
- `should_save_and_reconstitute_shipment()`
- `should_update_existing_shipment()`
- `should_return_empty_when_shipment_not_found_by_id()`

---

#### Rule 1.2: Find Shipments by Store ID
**As a** store operations query  
**I want to** retrieve all shipments assigned to a specific store  
**So that** store-level fulfillment can be managed

- ✅ Returns all `Shipment` aggregates matching given `StoreId`
- ✅ Returns empty list when no matching records exist

**Tests:**
- `should_find_shipments_by_store_id()`
- `should_return_empty_list_when_no_shipments_found_for_store_id()`

---

#### Rule 1.3: Find Shipments by Customer ID
**As a** customer support query  
**I want to** retrieve all shipments assigned to a specific customer  
**So that** customer deliveries can be tracked

- ✅ Returns all `Shipment` aggregates matching given `CustomerId`
- ✅ Returns empty list when no matching records exist

**Tests:**
- `should_find_shipments_by_customer_id()`
- `should_return_empty_list_when_no_shipments_found_for_customer_id()`

---

#### Rule 1.4: Find Shipments by Status
**As a** logistics dispatcher  
**I want to** retrieve all shipments matching a given status  
**So that** packages needing carrier pickup or dispatch are filtered

- ✅ Converts domain `ShipmentStatus` to DB column format and queries repository
- ✅ Returns all `Shipment` aggregates matching given `ShipmentStatus`
- ✅ Returns empty list when no matching records exist

**Tests:**
- `should_find_shipments_by_status()`
- `should_return_empty_list_when_no_shipments_found_for_status()`

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Infrastructure Persistence & Mapping** | | | |
| 1.1 - Save and Reconstitute Shipment | 🟡 In Progress | ✅ `should_save_and_reconstitute_shipment()`<br>⬜ `should_update_existing_shipment()`<br>⬜ `should_return_empty_when_shipment_not_found_by_id()` | `ShipmentRepositoryImpl.save(...)`<br>`ShipmentRepositoryImpl.findById(...)` |
| 1.2 - Find by Store ID | 🔴 TODO | ⬜ `should_find_shipments_by_store_id()`<br>⬜ `should_return_empty_list_when_no_shipments_found_for_store_id()` | `ShipmentRepositoryImpl.findByStoreId(...)` |
| 1.3 - Find by Customer ID | 🔴 TODO | ⬜ `should_find_shipments_by_customer_id()`<br>⬜ `should_return_empty_list_when_no_shipments_found_for_customer_id()` | `ShipmentRepositoryImpl.findByCustomerId(...)` |
| 1.4 - Find by Status | 🔴 TODO | ⬜ `should_find_shipments_by_status()`<br>⬜ `should_return_empty_list_when_no_shipments_found_for_status()` | `ShipmentRepositoryImpl.findByStatus(...)` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Related Documentation
- [Shipping Domain Aggregate](../domain/shipping/shipping-domain.md)
- [Shipping Application Layer](shipping-application.md)
- [Shipping API Layer](shipping-api.md) *(Upcoming)*