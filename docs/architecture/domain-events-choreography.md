# Domain Events Choreography Specification

This document defines the domain event choreography contracts, event payloads, listener responsibilities, and implementation progress across bounded contexts in the Modular Monolith application.

---

## 1. Overview & Architecture

Communication between bounded contexts follows an asynchronous event-driven choreography style within the monolith using Spring's event mechanism (`@TransactionalEventListener` and `ApplicationEventPublisher`).

### Choreography Flow:
- **Order Context** emits `OrderConfirmedEvent` and `OrderCancelledEvent`.
- **Inventory Context** listens to:
  - `OrderConfirmedEvent` -> queries order details (`storeId`, `items`) and calls `InventoryApplicationService.reduceStock(...)` per item
  - `OrderCancelledEvent` -> queries order details (`storeId`, `items`) and calls `InventoryApplicationService.replenishStock(...)` per item
  - `StockReducedEvent` / `StockReplenishedEvent` -> handled by `InventoryAuditEventListener`
- **Shipping Context** listens to:
  - `OrderConfirmedEvent` -> queries order details (`storeId`, `customerId`, `deliveryAddress`) and calls `ShipmentApplicationService.createShipment(...)`
  - `ShipmentCreatedEvent` / `ShipmentShippedEvent` / `ShipmentInTransitEvent` / `ShipmentDeliveredEvent` -> handled by `ShippingNotificationEventListener`

---

## 2. Event Payloads & Listener Contracts

### Category 1: Order to Inventory Event Choreography
- **Event:** `OrderConfirmedEvent`
  - **Source:** `com.ecommerce.order.domain.event.OrderConfirmedEvent`
  - **Payload:** `OrderId orderId`, `Instant occurredOn`
  - **Listener:** `com.ecommerce.inventory.infrastructure.messaging.InventoryEventListener`
  - **Action:** Fetches order line items via `OrderService` and invokes `InventoryApplicationService.reduceStock(ReduceStockCommand)`.
- **Event:** `OrderCancelledEvent`
  - **Source:** `com.ecommerce.order.domain.event.OrderCancelledEvent`
  - **Payload:** `OrderId orderId`, `Instant occurredOn`
  - **Listener:** `com.ecommerce.inventory.infrastructure.messaging.InventoryEventListener`
  - **Action:** Fetches order line items via `OrderService` and invokes `InventoryApplicationService.replenishStock(ReplenishStockCommand)`.

### Category 2: Order to Shipping Event Choreography
- **Event:** `OrderConfirmedEvent`
  - **Source:** `com.ecommerce.order.domain.event.OrderConfirmedEvent`
  - **Payload:** `OrderId orderId`, `Instant occurredOn`
  - **Listener:** `com.ecommerce.shipping.infrastructure.messaging.ShippingEventListener`
  - **Action:** Fetches order destination/customer info via `OrderService` and invokes `ShipmentApplicationService.createShipment(CreateShipmentCommand)`.

### Category 3: Shipping & Inventory Notification Listeners
- **Events:** `StockReducedEvent`, `StockReplenishedEvent`
  - **Source:** `com.ecommerce.inventory.domain.event`
  - **Listener:** `com.ecommerce.inventory.infrastructure.messaging.InventoryAuditEventListener`
  - **Action:** Records audit logs and telemetry for stock level changes.
- **Events:** `ShipmentCreatedEvent`, `ShipmentShippedEvent`, `ShipmentInTransitEvent`, `ShipmentDeliveredEvent`
  - **Source:** `com.ecommerce.shipping.domain.event`
  - **Listener:** `com.ecommerce.shipping.infrastructure.messaging.ShippingNotificationEventListener`
  - **Action:** Emits tracking telemetry and logs customer notification events for shipment state transitions.

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Order to Inventory Event Choreography** | | | |
| 1.1 - Order Confirmed -> Stock Reduced | 🟢 Done | ✅ `should_reduce_inventory_stock_when_order_confirmed()` | `InventoryEventListener.handleOrderConfirmed(...)` |
| 1.2 - Order Cancelled -> Stock Replenished | 🟢 Done | ✅ `should_replenish_inventory_stock_when_order_cancelled()` | `InventoryEventListener.handleOrderCancelled(...)` |
| **Category 2: Order to Shipping Event Choreography** | | | |
| 2.1 - Order Confirmed -> Shipment Created | 🟢 Done | ✅ `should_create_shipment_when_order_confirmed()` | `ShippingEventListener.handleOrderConfirmed(...)` |
| **Category 3: Shipping & Inventory Notification Listeners** | | | |
| 3.1 - Inventory Audit Listener | 🟢 Done | ✅ `should_handle_stock_reduced_event()`<br>✅ `should_handle_stock_replenished_event()` | `InventoryAuditEventListener` |
| 3.2 - Shipping Notification Listener | 🟢 Done | ✅ `should_handle_shipment_created_event()`<br>✅ `should_handle_shipment_shipped_event()`<br>✅ `should_handle_shipment_in_transit_event()`<br>✅ `should_handle_shipment_delivered_event()` | `ShippingNotificationEventListener` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Technical Debt & Future Improvements
- [ ] **Option A Refactoring: Explicit StoreId in Order Aggregate Root**
  - **Context:** The `ORDERS` DB table defines a mandatory `STORE_ID` column. Currently, `OrderDTO` uses a backwards-compatible default (`StoreId(1L)`), while `Order` domain aggregate relies on reconstitution/persistence mapping for `storeId`.
  - **Action Item:** Refactor `Order.create(customerId, storeId, items)`, `PlaceOrderCommand`, and relevant domain/API tests to pass `StoreId` explicitly through the domain aggregate root rather than defaulting in the DTO layer.

- [ ] **Explicit Delivery Address on Order Placement**
  - **Context:** Currently, `PlaceOrderCommand` and `Order` do not capture a physical delivery address; `ShippingEventListener` synthesizes a placeholder delivery address from customer details to satisfy `CreateShipmentCommand` constraints.
  - **Action Item:** Extend `PlaceOrderCommand`, `Order` aggregate, `OrderDTO`, and the `ORDERS` database schema to capture the customer's chosen delivery address at checkout time and propagate it directly to the shipping context.