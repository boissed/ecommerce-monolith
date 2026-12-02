# Shipping API Layer - REST Endpoints Specification

**Bounded Context:** Shipping  
**Layer:** API Layer  
**Base Path:** `/api/shipments`

---

## Overview

The Shipping API Layer exposes RESTful HTTP endpoints for creating new shipments, progressing shipment delivery lifecycles (`SHIPPED`, `IN_TRANSIT`, `DELIVERED`), and retrieving shipment records by ID, store ID, customer ID, or status. It handles HTTP request deserialization, payload validation, coordination with `ShipmentApplicationService`, response serialization, and standardized error handling.

---

## API Layer Responsibilities

- **REST Controller Mapping:**
  - `ShipmentController` mounted under `/api/shipments`
- **Request Validation:** Enforce syntactic and boundary validation on incoming payloads using Jakarta Validation constraints (`@Valid`, `@NotNull`, `@NotBlank`, `@Size`).
- **Application Coordination:** Delegate use cases to `ShipmentApplicationService` via commands (`CreateShipmentCommand`, `ShipPackageCommand`, `TrackShipmentInTransitCommand`, `DeliverShipmentCommand`) and queries (`GetShipmentQuery`).
- **Response Serialization:** Return clean DTO projections, headers (`Location`), and HTTP status codes (`201 Created`, `200 OK`).
- **Exception & Error Handling:** Map domain and application exceptions into standardized RFC 7807 `ProblemDetail` responses:
  - `ShipmentNotFoundException` -> `404 Not Found`
  - `IllegalShipmentStateException` -> `409 Conflict`
  - `ShipmentValidationException`, `MethodArgumentNotValidException`, `IllegalArgumentException` -> `400 Bad Request`

---

## Endpoints Specification

### Category 1: Command Endpoints (`/api/shipments`)

#### 1. Create Shipment
- **Method / Path:** `POST /api/shipments`
- **Description:** Creates a new shipment in `CREATED` status.
- **Request Body:** `CreateShipmentRequest`
  ```json
  {
    "storeId": 1,
    "customerId": 100,
    "deliveryAddress": "123 Main St, Springfield, OR"
  }
  ```
- **Validation Rules:**
  - `storeId`: Not null
  - `customerId`: Not null
  - `deliveryAddress`: Not blank, max 512 chars
- **Success Response:**
  - **Status:** `201 Created`
  - **Header:** `Location: /api/shipments/{id}`
  - **Body:** `ShipmentResponse`
    ```json
    {
      "shipmentId": {
        "value": 1
      },
      "storeId": {
        "value": 1
      },
      "customerId": {
        "value": 100
      },
      "deliveryAddress": "123 Main St, Springfield, OR",
      "status": "CREATED"
    }
    ```
- **Error Responses:**
  - `400 Bad Request` (Validation error or invalid delivery address)

---

#### 2. Mark Shipment as Shipped
- **Method / Path:** `PUT /api/shipments/{id}/ship`
- **Description:** Transitions a shipment status from `CREATED` to `SHIPPED`.
- **Path Variable:** `Long id`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `ShipmentResponse`
    ```json
    {
      "shipmentId": {
        "value": 1
      },
      "storeId": {
        "value": 1
      },
      "customerId": {
        "value": 100
      },
      "deliveryAddress": "123 Main St, Springfield, OR",
      "status": "SHIPPED"
    }
    ```
- **Error Responses:**
  - `404 Not Found` (Shipment does not exist)
  - `409 Conflict` (Shipment is not in `CREATED` status)

---

#### 3. Mark Shipment as In-Transit
- **Method / Path:** `PUT /api/shipments/{id}/in-transit`
- **Description:** Transitions a shipment status from `SHIPPED` to `IN_TRANSIT`.
- **Path Variable:** `Long id`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `ShipmentResponse`
    ```json
    {
      "shipmentId": {
        "value": 1
      },
      "storeId": {
        "value": 1
      },
      "customerId": {
        "value": 100
      },
      "deliveryAddress": "123 Main St, Springfield, OR",
      "status": "IN_TRANSIT"
    }
    ```
- **Error Responses:**
  - `404 Not Found` (Shipment does not exist)
  - `409 Conflict` (Shipment is not in `SHIPPED` status)

---

#### 4. Mark Shipment as Delivered
- **Method / Path:** `PUT /api/shipments/{id}/deliver`
- **Description:** Transitions a shipment status from `IN_TRANSIT` to `DELIVERED`.
- **Path Variable:** `Long id`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `ShipmentResponse`
    ```json
    {
      "shipmentId": {
        "value": 1
      },
      "storeId": {
        "value": 1
      },
      "customerId": {
        "value": 100
      },
      "deliveryAddress": "123 Main St, Springfield, OR",
      "status": "DELIVERED"
    }
    ```
- **Error Responses:**
  - `404 Not Found` (Shipment does not exist)
  - `409 Conflict` (Shipment is not in `IN_TRANSIT` status)

---

### Category 2: Query Endpoints (`/api/shipments`)

#### 5. Get Shipment by ID
- **Method / Path:** `GET /api/shipments/{id}`
- **Description:** Retrieves shipment details by unique identifier.
- **Path Variable:** `Long id`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `ShipmentResponse`
    ```json
    {
      "shipmentId": {
        "value": 1
      },
      "storeId": {
        "value": 1
      },
      "customerId": {
        "value": 100
      },
      "deliveryAddress": "123 Main St, Springfield, OR",
      "status": "CREATED"
    }
    ```
- **Error Responses:**
  - `404 Not Found` (Shipment does not exist)
  - `400 Bad Request` (Invalid ID format)

---

#### 6. List Shipments by Store ID
- **Method / Path:** `GET /api/shipments?storeId={storeId}`
- **Description:** Retrieves all shipments fulfilled by a specific store.
- **Query Parameter:** `Long storeId`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `List<ShipmentResponse>`
    ```json
    [
      {
        "shipmentId": {
          "value": 1
        },
        "storeId": {
          "value": 1
        },
        "customerId": {
          "value": 100
        },
        "deliveryAddress": "123 Main St, Springfield, OR",
        "status": "CREATED"
      }
    ]
    ```

---

#### 7. List Shipments by Customer ID
- **Method / Path:** `GET /api/shipments?customerId={customerId}`
- **Description:** Retrieves all shipments associated with a specific customer.
- **Query Parameter:** `Long customerId`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `List<ShipmentResponse>`
    ```json
    [
      {
        "shipmentId": {
          "value": 1
        },
        "storeId": {
          "value": 1
        },
        "customerId": {
          "value": 100
        },
        "deliveryAddress": "123 Main St, Springfield, OR",
        "status": "CREATED"
      }
    ]
    ```

---

#### 8. List Shipments by Status
- **Method / Path:** `GET /api/shipments?status={status}`
- **Description:** Retrieves all shipments matching a specific status (`CREATED`, `SHIPPED`, `IN_TRANSIT`, `DELIVERED`).
- **Query Parameter:** `ShipmentStatus status`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `List<ShipmentResponse>`
    ```json
    [
      {
        "shipmentId": {
          "value": 1
        },
        "storeId": {
          "value": 1
        },
        "customerId": {
          "value": 100
        },
        "deliveryAddress": "123 Main St, Springfield, OR",
        "status": "CREATED"
      }
    ]
    ```
- **Error Responses:**
  - `400 Bad Request` (Invalid status enum value)

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Command Endpoints** | | | |
| 1.1 - Create Shipment | 🟡 In Progress | ✅ `should_create_shipment()`<br>⬜ `should_return_bad_request_when_create_shipment_request_invalid()` | `ShipmentController.createShipment(...)` |
| 1.2 - Mark as Shipped | 🔴 TODO | ⬜ `should_mark_shipment_as_shipped()`<br>⬜ `should_return_not_found_when_shipping_non_existent_shipment()`<br>⬜ `should_return_conflict_when_shipping_from_invalid_state()` | `ShipmentController.shipPackage(...)` |
| 1.3 - Mark as In-Transit | 🔴 TODO | ⬜ `should_mark_shipment_as_in_transit()`<br>⬜ `should_return_not_found_when_tracking_in_transit_for_non_existent_shipment()`<br>⬜ `should_return_conflict_when_tracking_in_transit_from_invalid_state()` | `ShipmentController.trackShipmentInTransit(...)` |
| 1.4 - Mark as Delivered | 🔴 TODO | ⬜ `should_mark_shipment_as_delivered()`<br>⬜ `should_return_not_found_when_delivering_non_existent_shipment()`<br>⬜ `should_return_conflict_when_delivering_from_invalid_state()` | `ShipmentController.deliverShipment(...)` |
| **Category 2: Query Endpoints** | | | |
| 2.1 - Get Shipment by ID | 🔴 TODO | ⬜ `should_get_shipment_by_id()`<br>⬜ `should_return_not_found_when_shipment_not_found_by_id()` | `ShipmentController.getShipmentById(...)` |
| 2.2 - List Shipments by Store ID | 🔴 TODO | ⬜ `should_list_shipments_by_store_id()` | `ShipmentController.getShipments(...)` |
| 2.3 - List Shipments by Customer ID | 🔴 TODO | ⬜ `should_list_shipments_by_customer_id()` | `ShipmentController.getShipments(...)` |
| 2.4 - List Shipments by Status | 🔴 TODO | ⬜ `should_list_shipments_by_status()` | `ShipmentController.getShipments(...)` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Test Strategy (API Slice Tests)

- **Test Slice:** `@WebMvcTest(ShipmentController.class)` using `MockMvc`.
- **Global Error Handler:** `@Import(GlobalExceptionHandler.class)`.
- **Mocking:** Application layer service mocked via `@MockitoBean` (`ShipmentApplicationService`).
- **Payload Verification:** Request payload validation, header verification (`Location`), JSON response body assertions, and HTTP status codes.

---

## Related Documentation

- [Shipping Domain Aggregate](shipping-domain.md)
- [Shipping Application Layer](shipping-application.md)
- [Shipping Infrastructure Layer](shipping-infrastructure.md)