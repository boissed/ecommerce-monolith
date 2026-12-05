# Order API Layer - REST Endpoints Specification

**Bounded Context:** Order Management  
**Layer:** API Layer (REST / Web MVC)

---

## Overview

The Order API Layer exposes RESTful endpoints for order placement, cancellation, confirmation, and order retrieval. It interacts with the `OrderService` application interface, handles JSON serialization/deserialization, applies validation via Jakarta Validation (`jakarta.validation`), and converts domain/application exceptions into standardized RFC 7807 Problem Details responses.

---

## API Layer Responsibilities

- **REST Controller Mapping:**
  - `OrderController` mounted under `/api/orders`
- **Request Validation:** Enforce syntactic and boundary validation on incoming payloads using Jakarta Validation constraints (`@Valid`, `@NotNull`, `@NotEmpty`, `@Positive`, `@Min`).
- **Application Coordination:** Delegate use cases to `OrderService` via commands (`PlaceOrderCommand`, `ConfirmOrderCommand`, `CancelOrderCommand`) and queries (`GetOrderQuery`, `ListCustomerOrdersQuery`).
- **Pagination & Filtering:** Support query parameters (`customerId`, `status`, `page`, `size`) and map Spring Data `Page<OrderSummaryDTO>` to `Page<OrderSummaryResponse>`.
- **Response Serialization:** Return clean DTO projections, headers (`Location`, `Content-Type`), and HTTP status codes (`201 Created`, `200 OK`, `204 No Content`).
- **Exception & Error Handling:** Map domain and application exceptions into standardized RFC 7807 `ProblemDetail` responses:
  - `OrderNotFoundException` -> `404 Not Found`
  - `OrderAccessDeniedException` -> `403 Forbidden`
  - `OrderStateException` -> `409 Conflict`
  - `ProductNotFoundException` -> `400 Bad Request`
  - `MethodArgumentNotValidException`, `IllegalArgumentException` -> `400 Bad Request`

---

## REST Endpoints Overview

| Operation | HTTP Method | Endpoint | Success Status | Request Body | Response Body |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Place Order** | `POST` | `/api/orders` | `201 Created` | `PlaceOrderRequest` | `OrderIdResponse` + `Location` header |
| **Get Order Details** | `GET` | `/api/orders/{orderId}` | `200 OK` | None | `OrderResponse` |
| **Cancel Order** | `POST` | `/api/orders/{orderId}/cancel` | `204 No Content` | `CancelOrderRequest` | None |
| **Confirm Order** | `POST` | `/api/orders/{orderId}/confirm` | `204 No Content` | None | None |
| **List Customer Orders** | `GET` | `/api/orders?customerId={id}&status={status}&page=0&size=10` | `200 OK` | None | `Page<OrderSummaryResponse>` |

---

## Contracts & Payloads

### 1. Place Order (`POST /api/orders`)
- **Request Body (`PlaceOrderRequest`):**
  ```json
  {
    "customerId": 100,
    "items": [
      {
        "productId": 10,
        "quantity": 2
      }
    ]
  }
  ```
- **Validation Rules:**
    - `customerId`: `@NotNull`, `@Positive`
    - `items`: `@NotEmpty`, `@Valid`
    - `items[].productId`: `@NotNull`, `@Positive`
    - `items[].quantity`: `@NotNull`, `@Min(1)`
- **Response Header:** `Location: /api/orders/{orderId}`
- **Response Body (`OrderIdResponse`):**

```json
{
  "orderId": 1001
}
 ```

---

### 2. Get Order Details (`GET /api/orders/{orderId}`)
- **Header:** `X-Customer-Id: 100` (for ownership authorization)
- **Response Body (`OrderResponse`):**
  ```json
  {
    "orderId": 1001,
    "customerId": 100,
    "status": "PENDING",
    "totalAmount": 199.98,
    "items": [
      {
        "productId": 10,
        "productName": "Wireless Mouse",
        "unitPrice": 99.99,
        "quantity": 2,
        "subtotal": 199.98
      }
    ]
  }
  ```
---

### 3. Cancel Order (`POST /api/orders/{orderId}/cancel`)
- **Header / Body:** `X-Customer-Id: 100` or JSON body with `customerId` and optional `reason`
- **Response:** `204 No Content`

---

### 4. Confirm Order (`POST /api/orders/{orderId}/confirm`)
- **Response:** `204 No Content`

---

### 5. List Customer Orders (`GET /api/orders`)
- **Query Parameters:**
    - `customerId` (required, `Long`)
    - `status` (optional, string: `PENDING`, `CONFIRMED`, `CANCELLED`)
    - `page` (optional, default `0`)
    - `size` (optional, default `20`)
- **Response Body:** Paginated JSON array of order summaries.

---

## Error Handling (RFC 7807 Problem Details)

All errors return `application/problem+json`:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Invalid request parameters",
  "instance": "/api/orders"
}
```
### Exception to HTTP Status Mapping

| Exception | HTTP Status Code | RFC 7807 Title | Description |
| :--- | :--- | :--- | :--- |
| `OrderNotFoundException` | `404 Not Found` | Not Found | The requested order does not exist |
| `OrderAccessDeniedException` | `403 Forbidden` | Forbidden | Customer does not own the requested order |
| `OrderStateException` | `409 Conflict` | Conflict | Invalid order lifecycle transition requested |
| `ProductNotFoundException` | `400 Bad Request` | Bad Request | Referenced product does not exist |
| `MethodArgumentNotValidException` | `400 Bad Request` | Bad Request | Request payload validation failed |

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Order Placement Endpoint** | | | |
| 1.1 - Place Order | 🟢 Done | ✅ `should_return_201_when_place_order_is_valid()`<br>✅ `should_return_400_when_customer_id_is_missing()`<br>✅ `should_return_400_when_items_list_is_empty()`<br>✅ `should_return_400_when_quantity_is_invalid()` | `OrderController.placeOrder(...)` |
| **Category 2: Order Retrieval Endpoints** | | | |
| 2.1 - Get Order Details | 🟢 Done | ✅ `should_return_200_and_order_details_when_order_exists()`<br>✅ `should_return_404_when_order_not_found()`<br>✅ `should_return_403_when_customer_access_denied()` | `OrderController.getOrderDetails(...)` |
| 2.2 - List Customer Orders | 🟢 Done | ✅ `should_return_200_paginated_customer_orders()`<br>✅ `should_filter_customer_orders_by_status()` | `OrderController.listCustomerOrders(...)` |
| **Category 3: Order Lifecycle Management Endpoints** | | | |
| 3.1 - Cancel Order | 🟢 Done | ✅ `should_return_204_when_cancelling_order()`<br>✅ `should_return_409_when_cancelling_confirmed_order()` | `OrderController.cancelOrder(...)` |
| 3.2 - Confirm Order | 🟢 Done | ✅ `should_return_204_when_confirming_order()` | `OrderController.confirmOrder(...)` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Related Documentation
- [Order Domain Rules](order-domain.md) 
- [Order Application Layer](order-application.md)
- [Order Infrastructure Layer](order-infrastructure.md)