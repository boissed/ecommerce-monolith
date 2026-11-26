# Shipping Application Services - Business Rules & Specifications

**Bounded Context:** Shipping  
**Layer:** Application (`com.ecommerce.shipping.application`)

---

## Overview

The Shipping Application Layer orchestrates domain operations on the `Shipment` aggregate, coordinates with the domain repository (`ShipmentRepository`), and publishes domain events via the application event publisher (`DomainEventPublisher`). It also handles read queries returning `ShipmentResponse` DTOs.

---

## Commands, Queries & DTOs

### Commands

| Command | Fields | Description |
| :--- | :--- | :--- |
| `CreateShipmentCommand` | `Long storeId`, `Long customerId`, `String deliveryAddress` | Instructs the creation of a new shipment in `CREATED` status |
| `ShipPackageCommand` | `Long shipmentId` | Instructs marking an existing shipment as `SHIPPED` |
| `TrackShipmentInTransitCommand` | `Long shipmentId` | Instructs marking a shipment as `IN_TRANSIT` |
| `DeliverShipmentCommand` | `Long shipmentId` | Instructs marking a shipment as `DELIVERED` |

### Queries

| Query | Parameters | Return Type | Description |
| :--- | :--- | :--- | :--- |
| `GetShipmentQuery` | `Long shipmentId` | `ShipmentResponse` | Fetches shipment details by ID |
| `ListShipmentsByStoreQuery` | `Long storeId` | `List<ShipmentResponse>` | Fetches shipments assigned to a store |
| `ListShipmentsByCustomerQuery` | `Long customerId` | `List<ShipmentResponse>` | Fetches shipments for a recipient customer |
| `ListShipmentsByStatusQuery` | `ShipmentStatus status` | `List<ShipmentResponse>` | Fetches shipments by fulfillment status |

### Response DTO

| DTO | Fields | Description |
| :--- | :--- | :--- |
| `ShipmentResponse` | `Long shipmentId`, `Long storeId`, `Long customerId`, `String deliveryAddress`, `ShipmentStatus status` | Read representation of a shipment |

---

## Application Services & Business Rules

### Category 1: Command Services

#### Rule 1.1: Create Shipment
**As an** order fulfillment service  
**I want to** create a new shipment record  
**So that** warehouse handling and tracking can commence

- ✅ Creates aggregate in `CREATED` status with `StoreId`, `CustomerId`, and `deliveryAddress`
- ✅ Saves the shipment via `ShipmentRepository.save(shipment)`
- ✅ Publishes `ShipmentCreatedEvent` with the persisted `ShipmentId`
- ✅ Returns the newly created `ShipmentResponse`

**Tests:**
- `should_create_shipment_and_publish_event()`

---

#### Rule 1.2: Ship Package (CREATED -> SHIPPED)
**As a** warehouse operator  
**I want to** mark a shipment as shipped  
**So that** the dispatch is recorded and customer notified

- ✅ Finds shipment by `ShipmentId`
- ✅ Calls `shipment.markAsShipped()`
- ✅ Saves updated aggregate via `ShipmentRepository.save(shipment)`
- ✅ Publishes `ShipmentShippedEvent`
- ❌ Throws `ShipmentNotFoundException` if shipment ID does not exist

**Tests:**
- `should_ship_package_and_publish_event()`
- `should_throw_exception_when_shipping_non_existent_shipment()`

---

#### Rule 1.3: Track Shipment In-Transit (SHIPPED -> IN_TRANSIT)
**As a** carrier integration  
**I want to** update shipment to in-transit  
**So that** carrier movement is reflected in tracking

- ✅ Finds shipment by `ShipmentId`
- ✅ Calls `shipment.markAsInTransit()`
- ✅ Saves updated aggregate via `ShipmentRepository.save(shipment)`
- ✅ Publishes `ShipmentInTransitEvent`
- ❌ Throws `ShipmentNotFoundException` if shipment ID does not exist

**Tests:**
- `should_track_shipment_in_transit_and_publish_event()`
- `should_throw_exception_when_tracking_in_transit_for_non_existent_shipment()`

---

#### Rule 1.4: Deliver Shipment (IN_TRANSIT -> DELIVERED)
**As a** carrier integration  
**I want to** mark a shipment as delivered  
**So that** order fulfillment completes

- ✅ Finds shipment by `ShipmentId`
- ✅ Calls `shipment.markAsDelivered()`
- ✅ Saves updated aggregate via `ShipmentRepository.save(shipment)`
- ✅ Publishes `ShipmentDeliveredEvent`
- ❌ Throws `ShipmentNotFoundException` if shipment ID does not exist

**Tests:**
- `should_deliver_shipment_and_publish_event()`
- `should_throw_exception_when_delivering_non_existent_shipment()`

---

### Category 2: Query Services

#### Rule 2.1: Get Shipment by ID
**As a** client application  
**I want to** retrieve shipment details by ID  
**So that** current status and details are displayed

- ✅ Returns `ShipmentResponse` if found
- ❌ Throws `ShipmentNotFoundException` if not found

**Tests:**
- `should_get_shipment_by_id()`
- `should_throw_exception_when_shipment_not_found()`

---

#### Rule 2.2: List Shipments by Store
**As a** store manager  
**I want to** query shipments fulfilled by my store  
**So that** I can monitor local fulfillment operations

- ✅ Returns list of `ShipmentResponse` matching the given `StoreId`
- ✅ Returns empty list if no shipments found

**Tests:**
- `should_list_shipments_by_store()`

---

#### Rule 2.3: List Shipments by Customer
**As a** customer  
**I want to** query all my shipments  
**So that** I can track my incoming deliveries

- ✅ Returns list of `ShipmentResponse` matching the given `CustomerId`
- ✅ Returns empty list if no shipments found

**Tests:**
- `should_list_shipments_by_customer()`

---

#### Rule 2.4: List Shipments by Status
**As an** operations specialist  
**I want to** filter shipments by status  
**So that** I can handle delayed or pending packages

- ✅ Returns list of `ShipmentResponse` matching the given `ShipmentStatus`
- ✅ Returns empty list if no shipments found

**Tests:**
- `should_list_shipments_by_status()`

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Command Services** | | | |
| 1.1 - Create Shipment | 🟢 Done | ✅ `should_create_shipment_and_publish_event()` | `ShipmentApplicationService.createShipment(...)` |
| 1.2 - Ship Package | 🟢 Done | ✅ `should_ship_package_and_publish_event()`<br>✅ `should_throw_exception_when_shipping_non_existent_shipment()` | `ShipmentApplicationService.shipPackage(...)` |
| 1.3 - Track In-Transit | 🟢 Done | ✅ `should_track_shipment_in_transit_and_publish_event()`<br>✅ `should_throw_exception_when_tracking_in_transit_for_non_existent_shipment()` | `ShipmentApplicationService.trackShipmentInTransit(...)` |
| 1.4 - Deliver Shipment | 🔴 TODO | ⬜ `should_deliver_shipment_and_publish_event()`<br>⬜ `should_throw_exception_when_delivering_non_existent_shipment()` | `ShipmentApplicationService.deliverShipment(...)` |
| **Category 2: Query Services** | | | |
| 2.1 - Get Shipment by ID | 🔴 TODO | ⬜ `should_get_shipment_by_id()`<br>⬜ `should_throw_exception_when_shipment_not_found()` | `ShipmentApplicationService.getShipmentById(...)` |
| 2.2 - List by Store | 🔴 TODO | ⬜ `should_list_shipments_by_store()` | `ShipmentApplicationService.getShipmentsByStore(...)` |
| 2.3 - List by Customer | 🔴 TODO | ⬜ `should_list_shipments_by_customer()` | `ShipmentApplicationService.getShipmentsByCustomer(...)` |
| 2.4 - List by Status | 🔴 TODO | ⬜ `should_list_shipments_by_status()` | `ShipmentApplicationService.getShipmentsByStatus(...)` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Related Documentation
- [Shipping Domain Aggregate](../domain/shipping/shipping-domain.md)
- [Shipping Infrastructure Layer](shipping-infrastructure.md) *(Upcoming)*
- [Shipping API Layer](shipping-api.md) *(Upcoming)*