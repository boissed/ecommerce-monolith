---

# Order Application Layer - Use Cases

**Bounded Context:** Order Management  
**Layer:** Application Layer  
**Last Updated:** 2026-05-24  
**Status:** In Development

---

## Overview

The Order Application Layer orchestrates use cases for order management. It coordinates domain logic, manages transactions, publishes events, and provides the interface between the API layer (REST controllers) and the Domain layer.

This document defines the business operations the Order context supports, following Test-Driven Development (TDD) principles.

---

## Application Layer Responsibilities

- **Orchestration**: Coordinates domain operations and cross-context interactions
- **Transaction Management**: Ensures atomicity and consistency
- **Event Publishing**: Publishes domain events to other bounded contexts
- **Authorization**: Enforces access control rules
- **DTO Transformation**: Converts between API DTOs and Domain entities
- **Application Validation**: Validates request data before invoking domain logic

---

## Use Cases

### UC-1: Place Order

**Description:** Customer creates a new order with one or more items.

**Actor:** Customer

**Preconditions:**
- Customer is authenticated
- Products exist in catalog
- Items have valid product IDs and quantities

**Command:**
```java
PlaceOrderCommand {
    CustomerId customerId
    List<OrderItemRequest> items
}

OrderItemRequest {
    ProductId productId
    int quantity
}
```

**Query Result:**
```java
OrderId orderId
OrderStatus status (PENDING)
Money totalAmount
```

**Flow:**
1. Receive `PlaceOrderCommand` from API layer
2. Validate command (customer ID not null, items not empty)
3. Retrieve product prices from Product context (cross-context call)
4. Build list of `OrderItem` value objects with prices
5. Call domain: `Order.create(customerId, items)`
6. Persist Order entity via repository
7. Return `OrderId` to caller

**Postconditions:**
- Order is persisted in PENDING status
- Order total is calculated
- No domain events published yet (order not confirmed)

**Business Rules Applied:**
- Rule 1.1: Valid Order Creation
- Rule 1.2: Order Must Have Items
- Rule 1.3: Customer ID Required
- Rule 1.4: Total Calculation

**Exception Scenarios:**
- `OrderValidationException` if items are empty
- `OrderValidationException` if customer ID is null
- `ProductNotFoundException` if product doesn't exist (from Product context)
- `InvalidQuantityException` if quantity is zero or negative

**Related Domain Tests:**
- `should_create_order_with_customer_and_items()`
- `should_throw_exception_when_creating_order_without_items()`
- `should_throw_exception_when_customer_id_is_null()`
- `should_calculate_total_correctly()`

**Application Tests to Implement:**
- `should_place_order_successfully()`
- `should_retrieve_product_prices_from_product_context()`
- `should_throw_exception_when_product_not_found()`
- `should_persist_order_in_pending_status()`

---

### UC-2: Confirm Order

**Description:** System confirms a pending order after payment is successful.

**Actor:** System (triggered by Payment Service)

**Preconditions:**
- Order exists in PENDING status
- Payment has been processed successfully

**Command:**
```java
ConfirmOrderCommand {
    OrderId orderId
}
```

**Query Result:**
```java
void (success)
```

**Flow:**
1. Receive `ConfirmOrderCommand` from Payment Service
2. Load Order aggregate by ID from repository
3. Verify order exists
4. Call domain: `order.confirm()`
5. Persist updated Order
6. Retrieve domain events from aggregate
7. Publish `OrderConfirmedEvent` to message broker
8. Inventory Service reserves stock (event consumer)
9. Shipping Service prepares shipment (event consumer)

**Postconditions:**
- Order status is CONFIRMED
- `OrderConfirmedEvent` is published
- Transaction is committed
- Other services react to the event

**Business Rules Applied:**
- Rule 3.1: Confirm Pending Order
- Rule 3.2: Idempotent Confirm (safe to retry)

**Domain Events:**
- `OrderConfirmedEvent(orderId, timestamp)`

**Event Consumers:**
- **Inventory Service**: Reserves stock for order items
- **Shipping Service**: Creates shipment record
- **Notification Service**: Sends confirmation email

**Exception Scenarios:**
- `OrderNotFoundException` if order doesn't exist
- `OrderStateException` if order is CANCELLED
- No exception if already CONFIRMED (idempotent)

**Related Domain Tests:**
- `should_confirm_pending_order()`
- `should_be_idempotent_when_confirming_already_confirmed_order()`
- `should_throw_exception_when_confirming_cancelled_order()`

**Application Tests to Implement:**
- `should_confirm_order_and_publish_event()`
- `should_persist_confirmed_status()`
- `should_be_idempotent_when_order_already_confirmed()`
- `should_throw_exception_when_order_not_found()`
- `should_throw_exception_when_confirming_cancelled_order()`
- `should_rollback_transaction_if_event_publishing_fails()`

---

### UC-3: Cancel Order

**Description:** Customer cancels their pending order.

**Actor:** Customer

**Preconditions:**
- Order exists in PENDING status
- Customer is authenticated
- Customer owns the order

**Command:**
```java
CancelOrderCommand {
    OrderId orderId
    CustomerId requestingCustomerId
    String reason (optional)
}
```

**Query Result:**
```java
void (success)
```

**Flow:**
1. Receive `CancelOrderCommand` from API layer
2. Load Order aggregate by ID from repository
3. Verify order exists
4. Verify requesting customer owns the order (authorization)
5. Call domain: `order.cancel()`
6. Persist updated Order
7. Retrieve domain events from aggregate
8. Publish `OrderCancelledEvent` with reason
9. Payment Service processes refund (event consumer)

**Postconditions:**
- Order status is CANCELLED
- `OrderCancelledEvent` is published
- Refund is initiated

**Business Rules Applied:**
- Rule 3.3: Cancel Pending Order
- Rule 3.4: Cannot Cancel Confirmed Order
- Rule 3.5: Idempotent Cancel (safe to retry)

**Domain Events:**
- `OrderCancelledEvent(orderId, timestamp, reason)`

**Event Consumers:**
- **Payment Service**: Processes refund
- **Notification Service**: Sends cancellation email

**Exception Scenarios:**
- `OrderNotFoundException` if order doesn't exist
- `OrderStateException` if order is CONFIRMED
- `UnauthorizedException` if customer doesn't own the order
- No exception if already CANCELLED (idempotent)

**Related Domain Tests:**
- `should_cancel_pending_order()`
- `should_be_idempotent_when_cancelling_already_cancelled_order()`
- `should_throw_exception_when_cancelling_confirmed_order()`

**Application Tests to Implement:**
- `should_cancel_order_and_publish_event()`
- `should_persist_cancelled_status()`
- `should_throw_exception_when_customer_does_not_own_order()`
- `should_throw_exception_when_cancelling_confirmed_order()`
- `should_be_idempotent_when_order_already_cancelled()`
- `should_include_reason_in_event()`

---

### UC-4: Get Order Details

**Description:** Retrieve full details of a specific order.

**Actor:** Customer, Support Staff

**Preconditions:**
- Order exists
- Actor has permission to view order

**Query:**
```java
GetOrderQuery {
    OrderId orderId
    CustomerId requestingCustomerId (optional)
}
```

**Query Result:**
```java
OrderDTO {
    OrderId orderId
    CustomerId customerId
    List<OrderItemDTO> items
    OrderStatus status
    Money totalAmount
    Instant createdAt
    Instant updatedAt
}

OrderItemDTO {
    ProductId productId
    String productName (from Product context)
    Money price
    Quantity quantity
    Money subtotal
}
```

**Flow:**
1. Receive `GetOrderQuery` from API layer
2. Load Order aggregate by ID from repository
3. Verify order exists
4. Verify requesting customer has permission (if not admin/support)
5. Enrich with product names from Product context
6. Convert Order entity to OrderDTO
7. Return OrderDTO

**Postconditions:**
- Order details are returned to caller
- No state changes

**Authorization Rules:**
- Customer can only view their own orders
- Support staff/Admin can view all orders

**Exception Scenarios:**
- `OrderNotFoundException` if order doesn't exist
- `UnauthorizedException` if customer doesn't have permission

**Application Tests to Implement:**
- `should_return_order_details_for_owner()`
- `should_throw_exception_when_order_not_found()`
- `should_throw_exception_when_customer_does_not_own_order()`
- `should_allow_admin_to_view_any_order()`
- `should_enrich_with_product_names()`

---

### UC-5: List Customer Orders

**Description:** Retrieve paginated list of orders for a customer.

**Actor:** Customer

**Preconditions:**
- Customer is authenticated

**Query:**
```java
ListCustomerOrdersQuery {
    CustomerId customerId
    OrderStatus statusFilter (optional)
    Pageable pageable (page, size, sort)
}
```

**Query Result:**
```java
Page<OrderSummaryDTO> {
    List<OrderSummaryDTO> content
    int totalPages
    long totalElements
    int pageNumber
    int pageSize
}

OrderSummaryDTO {
    OrderId orderId
    OrderStatus status
    Money totalAmount
    int itemCount
    Instant createdAt
}
```

**Flow:**
1. Receive `ListCustomerOrdersQuery` from API layer
2. Verify customer is authenticated
3. Query repository for orders by customer ID
4. Apply optional status filter
5. Apply pagination and sorting
6. Convert Order entities to OrderSummaryDTOs
7. Return paginated results

**Postconditions:**
- List of customer's orders is returned
- No state changes

**Authorization Rules:**
- Customer can only list their own orders
- Support/Admin can list any customer's orders

**Exception Scenarios:**
- `UnauthorizedException` if customer is not authenticated

**Application Tests to Implement:**
- `should_return_customer_orders()`
- `should_filter_by_status()`
- `should_return_empty_list_when_no_orders()`
- `should_paginate_results()`
- `should_sort_by_created_date_descending()`

---

## Application Service Interface

### OrderService

**Responsibilities:**
- Orchestrate all order use cases
- Manage transactions
- Publish domain events
- Coordinate with Product context

**Methods:**
```java
public interface OrderService {
    // Commands
    OrderId placeOrder(PlaceOrderCommand command);
    void confirmOrder(ConfirmOrderCommand command);
    void cancelOrder(CancelOrderCommand command);
    
    // Queries
    OrderDTO getOrderDetails(GetOrderQuery query);
    Page<OrderSummaryDTO> listCustomerOrders(ListCustomerOrdersQuery query);
}
```

---

## Cross-Context Integration

### Product Context
**Use Case:** UC-1 (Place Order), UC-4 (Get Order Details)
- Retrieve product prices when placing order
- Retrieve product names when returning order details
- **Interface:** `ProductService.getProductPrices(List<ProductId>)`
- **Interface:** `ProductService.getProductNames(List<ProductId>)`

### Payment Context
**Use Case:** UC-2 (Confirm Order)
- Payment Service triggers order confirmation
- **Interface:** Consumes `PaymentSuccessfulEvent`

### Inventory Context
**Use Case:** UC-2 (Confirm Order)
- Inventory Service reserves stock after order confirmation
- **Interface:** Consumes `OrderConfirmedEvent`

### Shipping Context
**Use Case:** UC-2 (Confirm Order)
- Shipping Service creates shipment after order confirmation
- **Interface:** Consumes `OrderConfirmedEvent`

---

## Transaction Boundaries

Each use case runs in a **single transaction**:

| Use Case | Transaction Scope | Event Publishing |
|----------|------------------|------------------|
| UC-1: Place Order | Create + Persist Order | None |
| UC-2: Confirm Order | Load + Confirm + Persist + Publish Event | After commit |
| UC-3: Cancel Order | Load + Cancel + Persist + Publish Event | After commit |
| UC-4: Get Order | Read-only (no transaction) | None |
| UC-5: List Orders | Read-only (no transaction) | None |

**Event Publishing Strategy:**
- Events are published **after transaction commits** successfully
- Use **@TransactionalEventListener** (Spring) for reliable publishing
- Alternative: **Transactional Outbox Pattern** for guaranteed delivery

---

## Authorization Matrix

| Use Case | Customer (Self) | Customer (Other) | Support Staff | Admin | System |
|----------|----------------|------------------|---------------|-------|--------|
| UC-1: Place Order | ✅ | ❌ | ❌ | ✅ | ❌ |
| UC-2: Confirm Order | ❌ | ❌ | ❌ | ❌ | ✅ |
| UC-3: Cancel Order | ✅ | ❌ | ✅ | ✅ | ❌ |
| UC-4: Get Order | ✅ | ❌ | ✅ | ✅ | ❌ |
| UC-5: List Orders | ✅ | ❌ | ✅ | ✅ | ❌ |

---

## Implementation Status

| Use Case | Status | Service Method | Domain Logic | Application Tests |
|----------|--------|----------------|--------------|-------------------|
| UC-1: Place Order | 🔴 TODO | `placeOrder()` | ✅ `Order.create()` | 🔴 TODO |
| UC-2: Confirm Order | 🔴 TODO | `confirmOrder()` | ✅ `Order.confirm()` | 🔴 TODO |
| UC-3: Cancel Order | 🔴 TODO | `cancelOrder()` | ✅ `Order.cancel()` | 🔴 TODO |
| UC-4: Get Order | 🔴 TODO | `getOrderDetails()` | N/A (query) | 🔴 TODO |
| UC-5: List Orders | 🔴 TODO | `listCustomerOrders()` | N/A (query) | 🔴 TODO |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Test Strategy

### Application Layer Tests (Integration Tests)

**What to Test:**
- ✅ Use case orchestration (multiple steps)
- ✅ Transaction management (rollback on failure)
- ✅ Event publishing after transaction commits
- ✅ Cross-context integration (mocked Product Service)
- ✅ Authorization enforcement
- ✅ DTO transformation (entity → DTO)
- ✅ Repository interactions (save, load, query)

**What NOT to Test:**
- ❌ Domain logic (already tested in domain layer)
- ❌ Database internals (tested by infrastructure layer)
- ❌ REST API serialization (tested by API layer)

**Test Structure:**
```java
@SpringBootTest
@Transactional
class OrderServiceTest {
    
    @Autowired
    private OrderService orderService;
    
    @MockBean
    private ProductService productService; // Mock cross-context
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Test
    void should_place_order_successfully() {
        // Given: Mock product prices
        // When: Call placeOrder()
        // Then: Verify order is persisted in PENDING status
    }
}
```

---

## Next Steps

### Phase 1: Commands & DTOs (Current Phase)
1. ✅ Define all Commands (PlaceOrder, Confirm, Cancel)
2. ✅ Define all Queries (GetOrder, ListOrders)
3. ✅ Define all DTOs (OrderDTO, OrderSummaryDTO, OrderItemDTO)

### Phase 2: OrderService Implementation
1. Create `OrderService` interface
2. Implement `OrderServiceImpl`
3. Add `@Transactional` annotations
4. Implement event publishing

### Phase 3: Application Tests (TDD)
1. Write tests for UC-1 (Place Order)
2. Write tests for UC-2 (Confirm Order)
3. Write tests for UC-3 (Cancel Order)
4. Write tests for UC-4, UC-5 (Queries)

### Phase 4: Infrastructure Layer
1. Create `OrderRepository` (Spring Data JPA)
2. Map `Order` aggregate to ORDERS/ORDER_ITEMS tables
3. Implement event publishing infrastructure

### Phase 5: API Layer
1. Create `OrderController` (REST)
2. Map HTTP requests to commands/queries
3. Add OpenAPI documentation
4. Add API integration tests

---

## Related Documentation

- [Order Business Rules](../domain/order-business-rules.md) - Domain layer rules and invariants
- [Project Setup Chat](../project-setup-chat.md) - Initial project setup
- [DDD Architecture Overview](../ecommerce-ddd-monolith.txt) - Overall architecture

---

## Change Log

| Date | Author | Change |
|------|--------|--------|
| 2026-05-24 | You | Initial use cases defined |