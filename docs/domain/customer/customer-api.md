# Customer API Layer - REST Endpoints Specification

**Bounded Context:** Customer  
**Layer:** API Layer  
**Base Path:** `/api/customers`

---

## Overview

The Customer API Layer exposes RESTful HTTP endpoints for customer operations, handling HTTP request deserialization, payload validation, coordination with the `CustomerApplicationService`, HTTP response mapping, status code semantics, and REST exception handling.

---

## API Layer Responsibilities

- **REST Controller Mapping:** Expose clean REST endpoints under `/api/customers`.
- **Request Validation:** Enforce syntactic and boundary validation on incoming payloads using Jakarta Validation constraints (`@Valid`, `@NotBlank`, `@Email`, etc.).
- **Application Coordination:** Delegate use cases to `CustomerApplicationService` via application commands and queries.
- **Response Serialization:** Return appropriate HTTP status codes, headers (e.g., `Location`), and DTO payloads.
- **Exception & Error Handling:** Map domain and application exceptions into standardized HTTP error responses with appropriate HTTP status codes:
    - `CustomerNotFoundException` -> `404 Not Found`
    - `DuplicateCustomerEmailException` -> `409 Conflict`
    - `CustomerValidationException` / `MethodArgumentNotValidException` / `IllegalArgumentException` -> `400 Bad Request`

---

## Endpoints Specification

### 1. Register Customer

- **Method / Path:** `POST /api/customers`
- **Description:** Registers a new customer in the system.
- **Request Body:** `RegisterCustomerRequest`
  ```json
  {
    "email": "john.doe@example.com",
    "fullName": "John Doe"
  }
  ```
- **Validation Rules:**
    - `email`: Not blank, valid email format, max 255 chars
    - `fullName`: Not blank, max 255 chars
- **Success Response:**
    - **Status:** `201 Created`
    - **Header:** `Location: /api/customers/{id}`
    - **Body:**
      ```json
      {
        "id": 1
      }
      ```
- **Error Responses:**
    - `400 Bad Request` (Invalid payload or domain validation failure)
    - `409 Conflict` (Email already registered)

---

### 2. Get Customer by ID

- **Method / Path:** `GET /api/customers/{id}`
- **Description:** Retrieves customer profile details by ID.
- **Path Variable:** `Long id`
- **Success Response:**
    - **Status:** `200 OK`
    - **Body:** `CustomerResponseDto`
      ```json
      {
        "id": 1,
        "email": "john.doe@example.com",
        "fullName": "John Doe"
      }
      ```
- **Error Responses:**
    - `404 Not Found` (Customer does not exist)
    - `400 Bad Request` (Invalid ID format)

---

### 3. Get Customer by Email

- **Method / Path:** `GET /api/customers?email={email}`
- **Description:** Retrieves customer profile details by email address.
- **Query Parameter:** `String email`
- **Success Response:**
    - **Status:** `200 OK`
    - **Body:** `CustomerResponseDto`
      ```json
      {
        "id": 1,
        "email": "john.doe@example.com",
        "fullName": "John Doe"
      }
      ```
- **Error Responses:**
    - `404 Not Found` (Customer with specified email does not exist)
    - `400 Bad Request` (Invalid email parameter)

---

### 4. Update Customer Profile

- **Method / Path:** `PUT /api/customers/{id}`
- **Description:** Updates the profile information (email, full name) of an existing customer.
- **Path Variable:** `Long id`
- **Request Body:** `UpdateCustomerProfileRequest`
  ```json
  {
    "email": "john.updated@example.com",
    "fullName": "John Updated"
  }
  ```
- **Validation Rules:**
    - `email`: Not blank, valid email format, max 255 chars
    - `fullName`: Not blank, max 255 chars
- **Success Response:**
    - **Status:** `204 No Content`
- **Error Responses:**
    - `400 Bad Request` (Validation error)
    - `404 Not Found` (Customer not found)
    - `409 Conflict` (Email already in use by another customer)

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Store Aggregate Invariants** | | | |
| 1.1 - Valid Store Creation & Reconstitution | 🟢 Done | ✅ `should_create_store_with_valid_attributes()`<br>✅ `should_create_store_with_pre_assigned_id()`<br>✅ `should_reconstitute_store()`<br>✅ `should_throw_exception_when_reconstituting_store_with_null_id()` | `Store.create(...)`<br>`Store.reconstitute(...)` |
| 1.2 - Store Name Invariant | 🟢 Done | ✅ `should_throw_exception_when_store_name_is_blank()`<br>✅ `should_throw_exception_when_store_name_exceeds_max_length()` | `Store` validation |
| 1.3 - Address Invariant | 🟢 Done | ✅ `should_create_store_with_only_web_address()`<br>✅ `should_create_store_with_only_physical_address()`<br>✅ `should_throw_exception_when_store_has_no_address()`<br>✅ `should_throw_exception_when_web_address_exceeds_max_length()`<br>✅ `should_throw_exception_when_physical_address_exceeds_max_length()` | `Store` address validation |
| 1.4 - Geographic Coordinates Invariant | 🟢 Done | ✅ `should_throw_exception_when_only_latitude_is_provided()`<br>✅ `should_throw_exception_when_only_longitude_is_provided()`<br>✅ `should_throw_exception_when_latitude_is_out_of_range()`<br>✅ `should_throw_exception_when_longitude_is_out_of_range()` | `Store` coordinate validation |
| 1.5 - Logo Management | 🔴 TODO | ⬜ `should_attach_store_logo()`<br>⬜ `should_remove_store_logo()` | `StoreLogo` / `Store` |
| **Category 2: Inventory Aggregate Invariants** | | | |
| 2.1 - Valid Inventory Creation | 🔴 TODO | ⬜ `should_create_inventory_with_valid_attributes()`<br>⬜ `should_reconstitute_inventory()`<br>⬜ `should_throw_exception_when_creating_inventory_with_null_store_or_product()`<br>⬜ `should_throw_exception_when_initial_stock_is_negative()` | `Inventory.create(...)`<br>`Inventory.reconstitute(...)` |
| 2.2 - Stock Replenishment | 🔴 TODO | ⬜ `should_replenish_stock_successfully()`<br>⬜ `should_throw_exception_when_replenishing_with_null_quantity()` | `Inventory.replenishStock(...)` |
| 2.3 - Stock Reduction | 🔴 TODO | ⬜ `should_reduce_stock_successfully()`<br>⬜ `should_throw_insufficient_stock_exception_when_reducing_more_than_available()`<br>⬜ `should_throw_exception_when_reducing_with_null_quantity()` | `Inventory.reduceStock(...)` |
| 2.4 - Stock Availability Check | 🔴 TODO | ⬜ `should_check_stock_availability_correctly()` | `Inventory.isAvailable(...)` |
| **Category 3: Identity & Equality** | | | |
| 3.1 - Aggregate Equality | 🔴 TODO | ⬜ `should_verify_store_equality()`<br>⬜ `should_verify_inventory_equality()` | `Store.equals()`, `Inventory.equals()` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*




---

## Test Strategy (API Slice Tests)

- **Test Slice:** `@WebMvcTest(CustomerController.class)` using `MockMvc`.
- **Mocking:** Application layer mocked via `@MockitoBean` / `@MockBean CustomerApplicationService`.
- **Payload Verification:** JSON serialization/deserialization, headers, status codes, and error response bodies.

---

## Related Documentation

- [Customer Domain Business Rules](customer-domain.md)
- [Customer Application Layer](customer-application.md)
- [Customer Infrastructure Layer](customer-infrastructure.md)