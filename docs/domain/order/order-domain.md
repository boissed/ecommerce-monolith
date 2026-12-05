# Order Aggregate - Business Rules

**Bounded Context:** Order Management  
**Aggregate Root:** Order
---

## Overview

The Order aggregate represents a customer's purchase request in the e-commerce system.
It contains order items and manages the order lifecycle from creation to fulfillment.

---

## Database Schema Mapping

### `ORDERS` Table

| Column Name | DB Type | Domain Representation | Nullable | Description |
| :--- | :--- | :--- | :--- | :--- |
| `ORDER_ID` | `NUMBER` | `OrderId` (VO) | PK (Auto) | Unique order identifier |
| `ORDER_TMS` | `TIMESTAMP(6)` | `Instant` / `LocalDateTime` | NO | Timestamp when the order was placed |
| `CUSTOMER_ID` | `NUMBER` | `CustomerId` (VO) | NO (FK) | Reference to `CUSTOMERS` table |
| `ORDER_STATUS` | `VARCHAR2(10)` | `OrderStatus` (Enum) | NO | Order status (`CANCELLED`, `COMPLETE`, `OPEN`, `PAID`, `REFUNDED`, `SHIPPED`) |
| `STORE_ID` | `NUMBER` | `StoreId` (VO) | NO (FK) | Reference to `STORES` table |

*Constraint:* `ORDERS_STATUS_C` (`ORDER_STATUS IN ('CANCELLED', 'COMPLETE', 'OPEN', 'PAID', 'REFUNDED', 'SHIPPED')`)

### `ORDER_ITEMS` Table

| Column Name | DB Type | Domain Representation | Nullable | Description |
| :--- | :--- | :--- | :--- | :--- |
| `ORDER_ID` | `NUMBER` | Part of Composite PK / `OrderId` | PK (FK) | Reference to parent `ORDERS` |
| `LINE_ITEM_ID` | `NUMBER` | `LineItemId` / `int` | PK | Sequential line item identifier within the order |
| `PRODUCT_ID` | `NUMBER` | `ProductId` (VO) | NO (FK) | Reference to `PRODUCTS` (Shared Kernel) |
| `UNIT_PRICE` | `NUMBER(10,2)` | `Money` / `BigDecimal` | NO | Price per unit at purchase time |
| `QUANTITY` | `NUMBER` | `Quantity` / `int` | NO | Ordered quantity (positive) |
| `SHIPMENT_ID` | `NUMBER` | `ShipmentId` (VO) | YES (FK) | Reference to `SHIPMENTS` (Fulfillment context) |

*Constraints:*
- `ORDER_ITEMS_PK`: Composite primary key on (`ORDER_ID`, `LINE_ITEM_ID`)
- `ORDER_ITEMS_PRODUCT_U`: Unique constraint on (`PRODUCT_ID`, `ORDER_ID`)

---

## Business Rules

### Category 1: Order Creation

#### Rule 1.1: Valid Order Creation
**As a** customer  
**I want to** create an order with items  
**So that** I can purchase products

- ✅ Order is created with a unique ID
- ✅ Order starts in `PENDING` status
- ✅ Total amount is automatically calculated
- ✅ Customer ID must be provided

**Test:** `should_create_order_with_customer_and_items()`

---

#### Rule 1.2: Order Must Have Items
**As a** system  
**I want to** prevent empty orders  
**So that** we don't process invalid orders

- ❌ Order cannot be created without at least one item
- ❌ Throws `OrderValidationException`
- ❌ Error message: "Order must have at least one item"

**Test:** `should_throw_exception_when_creating_order_without_items()`

---

#### Rule 1.3: Customer ID Required
**As a** system  
**I want to** ensure every order has a customer  
**So that** we know who placed the order

- ❌ Order cannot be created with null customer ID
- ❌ Throws `OrderValidationException`

**Test:** `should_throw_exception_when_customer_id_is_null()`

---

#### Rule 1.4: Total Calculation
**As a** system  
**I want to** automatically calculate order total  
**So that** pricing is always accurate

- ✅ Order total = sum of all item subtotals
- ✅ Item subtotal = price × quantity
- ✅ Total is recalculated when items change

**Test:** `should_calculate_total_correctly()`

---

### Category 2: Order Items

#### Rule 2.1: Valid Order Item
**As a** system  
**I want to** ensure order items have valid data  
**So that** we can fulfill orders correctly

- ✅ Item has product ID, price, and quantity
- ✅ Price must be positive (> 0)
- ✅ Quantity must be at least 1

**Test:** `should_create_order_item_with_valid_data()`

---

#### Rule 2.2: Positive Price Required
**As a** system  
**I want to** reject items with invalid prices  
**So that** we don't have negative or zero-cost items

- ❌ Price cannot be zero or negative
- ❌ Throws `OrderValidationException`

**Test:** `should_throw_exception_when_price_is_negative()`

---

#### Rule 2.3: Positive Quantity Required
**As a** system  
**I want to** reject items with invalid quantities  
**So that** we know what to ship

- ❌ Quantity cannot be zero or negative
- ❌ Throws `OrderValidationException`

**Test:** `should_throw_exception_when_quantity_is_zero()`

---

### Category 3: Order Lifecycle

#### Rule 3.1: Confirm Pending Order
**As a** system  
**I want to** confirm pending orders  
**So that** they can be processed for fulfillment

- ✅ Pending order can be confirmed
- ✅ Status changes to `CONFIRMED`
- ✅ Publishes `OrderConfirmedEvent`

**Test:** `should_confirm_pending_order()`

---

#### Rule 3.2: Idempotent Order Confirmation
**As a** system  
**I want to** allow confirming already confirmed orders idempotently  
**So that** duplicate or retry requests do not cause errors or publish duplicate events

- ✅ Confirmed order remains in `CONFIRMED` status
- ✅ No exception is thrown
- ✅ No additional `OrderConfirmedEvent` is published

**Test:** `should_be_idempotent_when_confirming_already_confirmed_order()`

---

#### Rule 3.3: Cancel Pending Order
**As a** customer  
**I want to** cancel my pending order  
**So that** I'm not charged

- ✅ Pending order can be cancelled
- ✅ Status changes to `CANCELLED`
- ✅ Publishes `OrderCancelledEvent`

**Test:** `should_cancel_pending_order()`

---

#### Rule 3.4: Cannot Cancel Confirmed Order
**As a** system  
**I want to** prevent cancelling confirmed orders  
**So that** fulfillment isn't disrupted

- ❌ Confirmed order cannot be cancelled
- ❌ Throws `OrderStateException`
- ❌ Message: "Cannot cancel confirmed order"

**Test:** `should_throw_exception_when_cancelling_confirmed_order()`

---

#### Rule 3.5: Idempotent Order Cancellation
**As a** system  
**I want to** allow cancelling already cancelled orders idempotently  
**So that** duplicate cancellation requests do not cause errors or publish duplicate events

- ✅ Cancelled order remains in `CANCELLED` status
- ✅ No exception is thrown
- ✅ No additional `OrderCancelledEvent` is published

**Test:** `should_be_idempotent_when_cancelling_already_cancelled_order()`

---

#### Rule 3.6: Cannot Confirm Cancelled Order
**As a** system  
**I want to** prevent confirming cancelled orders  
**So that** cancelled orders are not fulfilled

- ❌ Cancelled order cannot be confirmed
- ❌ Throws `OrderStateException`
- ❌ Message: "Cannot confirm cancelled order"

**Test:** `should_throw_exception_when_confirming_cancelled_order()`

---

## Domain Events

### OrderConfirmedEvent
**Triggered when:** Order status changes to CONFIRMED  
**Contains:** orderId, confirmedAt timestamp  
**Consumers:** Inventory service, Shipping service

### OrderCancelledEvent
**Triggered when:** Order status changes to CANCELLED  
**Contains:** orderId, cancelledAt timestamp, reason  
**Consumers:** Payment service (refund), Inventory service

---
## State Diagram

```
[PENDING]
   |
   |---> confirm() ---> [CONFIRMED] ⟲ confirm() (idempotent, no-op)
   |                         |
   |                         +--> cancel() ❌ throws OrderStateException
   |
   +---> cancel() ----> [CANCELLED] ⟲ cancel() (idempotent, no-op)
                             |
                             +--> confirm() ❌ throws OrderStateException
```
**Valid Transitions:**
- PENDING → CONFIRMED (via `confirm()`) ✅
- PENDING → CANCELLED (via `cancel()`) ✅
- CONFIRMED → CONFIRMED (via `confirm()`) ✅ (idempotent, no event published)
- CANCELLED → CANCELLED (via `cancel()`) ✅ (idempotent, no event published)

**Invalid Transitions:**
- CONFIRMED → CANCELLED (via `cancel()`) ❌ throws "Cannot cancel confirmed order"
- CANCELLED → CONFIRMED (via `confirm()`) ❌ throws "Cannot confirm cancelled order"

**Idempotency:**
- Calling `confirm()` on an already-confirmed order is safe (no-op, no new event)
- Calling `cancel()` on an already-cancelled order is safe (no-op, no new event)
- This makes operations retry-safe and prevents duplicate event publishing

**State Invariants:**
- An order in CONFIRMED state cannot be cancelled
- An order in CANCELLED state cannot be confirmed
- Once in a terminal state (CONFIRMED or CANCELLED), only idempotent operations are allowed

## Invariants (Always True)

1. Order ID is never null or empty
2. Customer ID is never null
3. Order has at least one item
4. Total amount equals sum of item subtotals
5. Status is always one of: PENDING, CONFIRMED, CANCELLED
6. Once CONFIRMED, cannot transition to CANCELLED
7. Once CANCELLED, cannot transition to CONFIRMED

---
## Future Lifecycle Enhancements & Cross-Context Statuses

The underlying Oracle `CO` database schema supports additional fulfillment statuses:
`OPEN`, `PAID`, `COMPLETE`, `SHIPPED`, `CANCELLED`, `REFUNDED`.

- **`PENDING` (Domain)** maps to database `OPEN`.
- **`CONFIRMED` (Domain)** maps to database `PAID`.
- **`COMPLETE` / `SHIPPED` (Database)**: To be integrated in Phase 6+ when the **Shipping Bounded Context** handles package dispatch and delivery confirmation.
- **`REFUNDED` (Database)**: To be integrated when the **Payment/Refund Bounded Context** handles monetary return workflows after cancellation.

---


## Implementation Status

| Rule | Status | Test | Code |
|------|--------|------|------|
| **Category 1: Order Creation** |
| 1.1 - Valid Creation | 🟢 Done | ✅ `should_create_order_with_customer_and_items()` | ✅ Implemented |
| 1.2 - Must Have Items | 🟢 Done | ✅ `should_throw_exception_when_creating_order_without_items()` | ✅ Implemented |
| 1.3 - Customer Required | 🟢 Done | ✅ `should_throw_exception_when_customer_id_is_null()` | ✅ Implemented |
| 1.4 - Total Calculation | 🟢 Done | ✅ `should_calculate_total_correctly()` | ✅ Implemented |
| **Category 2: Order Items** |
| 2.1 - Valid Order Item | 🟢 Done | ✅ `should_create_order_item_with_valid_data()` | ✅ Implemented |
| 2.2 - Positive Price | 🟢 Done | ✅ Enforced by `Money` value object | ✅ Implemented |
| 2.3 - Positive Quantity | 🟢 Done | ✅ Enforced by `Quantity` value object | ✅ Implemented |
| **Category 3: Order Lifecycle** |
| 3.1 - Confirm Pending | 🟢 Done | ✅ `should_confirm_pending_order()` | ✅ Implemented |
| 3.2 - Idempotent Confirm | 🟢 Done | ✅ `should_be_idempotent_when_confirming_already_confirmed_order()` | ✅ Implemented |
| 3.3 - Cancel Pending | 🟢 Done | ✅ `should_cancel_pending_order()` | ✅ Implemented |
| 3.4 - Cannot Cancel Confirmed | 🟢 Done | ✅ `should_throw_exception_when_cancelling_confirmed_order()` | ✅ Implemented |
| 3.5 - Idempotent Cancel | 🟢 Done | ✅ `should_be_idempotent_when_cancelling_already_cancelled_order()` | ✅ Implemented |
| 3.6 - Cannot Confirm Cancelled | 🟢 Done | ✅ `should_throw_exception_when_confirming_cancelled_order()` | ✅ Implemented |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

**Notes:**
- Rules 2.2 and 2.3 (price/quantity validation) are enforced by value objects (`Money` and `Quantity`), not by explicit tests in `OrderTest`
- All lifecycle transitions are tested, including idempotent behavior
- Total calculation has dedicated test with multiple items and decimal values

---

## Related Documentation
- [Order Application Layer](order-application.md)
- [Order Infrastructure Layer](order-infrastructure.md)
- [Order API Layer](order-api.md)
