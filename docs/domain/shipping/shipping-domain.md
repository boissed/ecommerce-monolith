# Shipment Aggregate - Business Rules

**Bounded Context:** Shipping  
**Aggregates:** Shipment

---

## Overview

The Shipping bounded context is responsible for package fulfillment, dispatch tracking, and delivery status management. It maps directly to the Oracle `SHIPMENTS` table.

---

## Database Schema Mapping

### `SHIPMENTS` Table

| Column Name | DB Type | Domain Representation | Nullable | Description |
| :--- | :--- | :--- | :--- | :--- |
| `SHIPMENT_ID` | `NUMBER` | `ShipmentId` (VO) | PK (Auto) | Unique shipment identifier |
| `STORE_ID` | `NUMBER` | `StoreId` (VO) | NO (FK) | Reference to fulfillment store (`STORES`) |
| `CUSTOMER_ID` | `NUMBER` | `CustomerId` (VO) | NO (FK) | Reference to recipient customer (`CUSTOMERS`) |
| `DELIVERY_ADDRESS` | `VARCHAR2(512)` | `DeliveryAddress` (VO) / `String` | NO | Recipient physical delivery address (max 512 chars) |
| `SHIPMENT_STATUS` | `VARCHAR2(100)` | `ShipmentStatus` (Enum) | NO | Current shipment status (`CREATED`, `SHIPPED`, `IN-TRANSIT`, `DELIVERED`) |

*Constraint:* `SHIPMENT_STATUS_C` (`shipment_status IN ('CREATED', 'SHIPPED', 'IN-TRANSIT', 'DELIVERED')`)

---

## Business Rules

### Category 1: Shipment Aggregate Invariants & Lifecycle

#### Rule 1.1: Valid Shipment Creation & Reconstitution
**As an** order fulfillment service  
**I want to** create a new shipment record in `CREATED` status  
**So that** fulfillment tracking can begin for an order

- ✅ Shipment can be created without an ID (new entity) or with a pre-assigned `ShipmentId`
- ✅ Initial status must always be `CREATED` upon creation
- ✅ Shipment can be reconstituted with an existing `ShipmentId` and valid status
- ❌ Creation with null `StoreId` throws `ShipmentValidationException`
- ❌ Creation with null `CustomerId` throws `ShipmentValidationException`
- ❌ Creation with null or blank `deliveryAddress` throws `ShipmentValidationException`
- ❌ Creation with `deliveryAddress` exceeding 512 characters throws `ShipmentValidationException`
- ❌ Reconstitution with null `ShipmentId` throws `ShipmentValidationException`
- ❌ Reconstitution with null `ShipmentStatus` throws `ShipmentValidationException`

**Tests:**
- `should_create_shipment_with_valid_attributes()`
- `should_create_shipment_with_pre_assigned_id()`
- `should_reconstitute_shipment()`
- `should_throw_exception_when_reconstituting_shipment_with_null_id()`
- `should_throw_exception_when_creating_shipment_with_null_store_id()`
- `should_throw_exception_when_creating_shipment_with_null_customer_id()`
- `should_throw_exception_when_creating_shipment_with_invalid_delivery_address()`

---

### Category 2: Status Transitions & Domain Events

#### Rule 2.1: Dispatch Shipment (CREATED -> SHIPPED)
**As a** warehouse operator  
**I want to** mark a shipment as shipped  
**So that** the system records package dispatch from the store

- ✅ Allowed transition: `CREATED` -> `SHIPPED`
- ✅ Emits `ShipmentShippedEvent`
- ❌ Transitioning to `SHIPPED` from any status other than `CREATED` throws `IllegalShipmentStateException`

**Tests:**
- `should_transition_from_created_to_shipped()`
- `should_throw_exception_when_shipping_from_invalid_state()`

---

#### Rule 2.2: In-Transit Tracking (SHIPPED -> IN_TRANSIT)
**As a** logistics carrier  
**I want to** mark a shipment as in-transit  
**So that** customer and operations teams can track carrier movement

- ✅ Allowed transition: `SHIPPED` -> `IN_TRANSIT`
- ✅ Emits `ShipmentInTransitEvent`
- ❌ Transitioning to `IN_TRANSIT` from any status other than `SHIPPED` throws `IllegalShipmentStateException`

**Tests:**
- `should_transition_from_shipped_to_in_transit()`
- `should_throw_exception_when_setting_in_transit_from_invalid_state()`

---

#### Rule 2.3: Delivery Completion (IN_TRANSIT -> DELIVERED)
**As a** logistics carrier  
**I want to** mark a shipment as delivered  
**So that** order fulfillment is completed

- ✅ Allowed transition: `IN_TRANSIT` -> `DELIVERED`
- ✅ Emits `ShipmentDeliveredEvent`
- ❌ Transitioning to `DELIVERED` from any status other than `IN_TRANSIT` throws `IllegalShipmentStateException`

**Tests:**
- `should_transition_from_in_transit_to_delivered()`
- `should_throw_exception_when_delivering_from_invalid_state()`

---

### Category 3: Identity & Equality

#### Rule 3.1: Aggregate Equality
**As a** system  
**I want** aggregate equality and hashcode based on unique `ShipmentId`  
**So that** entities representing the same identity are treated as equal

- ✅ `Shipment` equality is based on `ShipmentId`

**Test:** `should_verify_shipment_equality()`

---

## Domain Events

### ShipmentCreatedEvent
**Triggered when:** A new shipment is created in `CREATED` status  
**Contains:** `shipmentId`, `storeId`, `customerId`, `deliveryAddress`, `occurredAt`

### ShipmentShippedEvent
**Triggered when:** A shipment transitions to `SHIPPED`  
**Contains:** `shipmentId`, `occurredAt`

### ShipmentInTransitEvent
**Triggered when:** A shipment transitions to `IN_TRANSIT`  
**Contains:** `shipmentId`, `occurredAt`

### ShipmentDeliveredEvent
**Triggered when:** A shipment transitions to `DELIVERED`  
**Contains:** `shipmentId`, `occurredAt`

---

## Invariants (Always True)

1. `ShipmentId` is non-null when retrieved from persistence.
2. `Shipment.storeId` and `Shipment.customerId` are never null.
3. `Shipment.deliveryAddress` is never null or blank and <= 512 characters.
4. `Shipment.status` is never null and follows the strict forward lifecycle: `CREATED` -> `SHIPPED` -> `IN_TRANSIT` -> `DELIVERED`.

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Shipment Aggregate Invariants** | | | |
| 1.1 - Valid Shipment Creation | 🟢 Done | ✅ `should_create_shipment_with_valid_attributes()` | `Shipment.create(...)` |
| 1.1 - Pre-assigned ID Creation | 🟢 Done | ✅ `should_create_shipment_with_pre_assigned_id()` | `Shipment.create(...)` |
| 1.1 - Reconstitution | 🟢 Done | ✅ `should_reconstitute_shipment()`<br>✅ `should_throw_exception_when_reconstituting_shipment_with_null_id()`<br>✅ `should_throw_exception_when_reconstituting_shipment_with_null_status()` | `Shipment.reconstitute(...)` |
| 1.1 - Store & Customer ID Validation | 🟢 Done | ✅ `should_throw_exception_when_creating_shipment_with_null_store_id()`<br>✅ `should_throw_exception_when_creating_shipment_with_null_customer_id()` | `Shipment` validation |
| 1.1 - Delivery Address Validation | 🟢 Done | ✅ `should_throw_exception_when_delivery_address_is_blank()`<br>✅ `should_throw_exception_when_delivery_address_exceeds_max_length()` | `Shipment` / `DeliveryAddress` |
| **Category 2: Status Transitions & Events** | | | |
| 2.1 - CREATED -> SHIPPED | 🟢 Done | ✅ `should_transition_from_created_to_shipped()`<br>✅ `should_throw_exception_when_shipping_from_invalid_state()` | `Shipment.markAsShipped()` |
| 2.2 - SHIPPED -> IN_TRANSIT | 🟢 Done | ✅ `should_transition_from_shipped_to_in_transit()`<br>✅ `should_throw_exception_when_setting_in_transit_from_invalid_state()` | `Shipment.markAsInTransit()` |
| 2.3 - IN_TRANSIT -> DELIVERED | 🔴 TODO | ⬜ `should_transition_from_in_transit_to_delivered()`<br>⬜ `should_throw_exception_when_delivering_from_invalid_state()` | `Shipment.markAsDelivered()` |
| **Category 3: Identity & Equality** | | | |
| 3.1 - Aggregate Equality | 🔴 TODO | ⬜ `should_verify_shipment_equality()` | `Shipment.equals()` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*



---

## Related Documentation
- [Shipping Application Layer](shipping-application.md) *(Upcoming)*
- [Shipping Infrastructure Layer](shipping-infrastructure.md) *(Upcoming)*
- [Shipping API Layer](shipping-api.md) *(Upcoming)*