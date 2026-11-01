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

| Use Case | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Customer Registration Endpoint** | | | |
| API-1.1 - Register Customer (201 Created) | 🟢 Done | ✅ `should_return_201_when_register_customer_is_valid()` | `CustomerController.registerCustomer(...)` |
| API-1.2 - Register Customer Validation Error (400 Bad Request) | 🟢 Done | ✅ `should_return_400_when_email_is_blank()`<br>✅ `should_return_400_when_email_is_invalid_format()`<br>✅ `should_return_400_when_full_name_is_blank()` | `CustomerController.registerCustomer(...)` |
| API-1.3 - Register Customer Duplicate Email (409 Conflict) | 🟢 Done | ✅ `should_return_409_when_registering_with_duplicate_email()` | `CustomerController.registerCustomer(...)` |
| **Category 2: Customer Retrieval Endpoints** | | | |
| API-2.1 - Get Customer by ID (200 OK) | 🟢 Done | ✅ `should_get_customer_by_id_and_return_200_ok()` | `CustomerController.getCustomerById(...)` |
| API-2.2 - Get Customer by ID Not Found (404 Not Found) | 🟢 Done | ✅ `should_return_404_when_customer_not_found_by_id()` | `CustomerController.getCustomerById(...)` |
| API-2.3 - Get Customer by Email (200 OK) | 🟢 Done | ✅ `should_get_customer_by_email_and_return_200_ok()` | `CustomerController.getCustomerByEmail(...)` |
| API-2.4 - Get Customer by Email Not Found (404 Not Found) | 🟢 Done | ✅ `should_return_404_when_customer_not_found_by_email()` | `CustomerController.getCustomerByEmail(...)` |
| **Category 3: Customer Profile Update Endpoint** | | | |
| API-3.1 - Update Customer Profile (204 No Content) | 🟢 Done | ✅ `should_update_customer_profile_and_return_204_no_content()` | `CustomerController.updateCustomerProfile(...)` |
| API-3.2 - Update Customer Profile Validation Error (400 Bad Request) | 🟢 Done | ✅ `should_return_400_when_updating_profile_with_blank_email()`<br>✅ `should_return_400_when_updating_profile_with_invalid_email_format()`<br>✅ `should_return_400_when_updating_profile_with_blank_full_name()` | `CustomerController.updateCustomerProfile(...)` |
| API-3.3 - Update Customer Profile Not Found (404 Not Found) | 🟢 Done | ✅ `should_return_404_when_updating_missing_customer()` | `CustomerController.updateCustomerProfile(...)` |
| API-3.4 - Update Customer Profile Duplicate Email (409 Conflict) | 🟢 Done | ✅ `should_return_409_when_updating_profile_with_duplicate_email()` | `CustomerController.updateCustomerProfile(...)` |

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