# Inventory API Layer - REST Endpoints Specification

**Bounded Context:** Inventory  
**Layer:** API Layer  
**Base Paths:** `/api/stores`, `/api/inventory`

---

## Overview

The Inventory API Layer exposes RESTful HTTP endpoints for managing physical and digital store locations and tracking product stock levels across stores. It handles HTTP request deserialization, payload validation, multipart file uploads for store logos, coordination with `StoreApplicationService` and `InventoryApplicationService`, response serialization, and standardized error handling.

---

## API Layer Responsibilities

- **REST Controller Mapping:**
  - `StoreController` mounted under `/api/stores`
  - `InventoryController` mounted under `/api/inventory`
- **Request Validation:** Enforce syntactic and boundary validation on incoming payloads using Jakarta Validation constraints (`@Valid`, `@NotBlank`, `@Size`, `@NotNull`, `@Min`, `@DecimalMin`, `@DecimalMax`, etc.).
- **Application Coordination:** Delegate use cases to `StoreApplicationService` and `InventoryApplicationService` via commands and queries.
- **Multipart & Binary Handling:** Support logo uploads (`multipart/form-data`) and downloads with appropriate media types.
- **Response Serialization:** Return clean DTO projections, headers (`Location`, `Content-Type`), and HTTP status codes (`201 Created`, `200 OK`, `204 No Content`).
- **Exception & Error Handling:** Map domain and application exceptions into standardized RFC 7807 `ProblemDetail` responses:
  - `StoreNotFoundException`, `InventoryNotFoundException` -> `404 Not Found`
  - `StoreAlreadyExistsException`, `InventoryAlreadyExistsException` -> `409 Conflict`
  - `InsufficientStockException` -> `409 Conflict`
  - `StoreValidationException`, `InventoryValidationException`, `MethodArgumentNotValidException`, `IllegalArgumentException` -> `400 Bad Request`

---

## Endpoints Specification

### Category 1: Store REST Endpoints (`/api/stores`)

#### 1. Create Store
- **Method / Path:** `POST /api/stores`
- **Description:** Registers a new store location.
- **Request Body:** `CreateStoreRequest`
  ```json
  {
    "storeName": "Main Flagship Store",
    "webAddress": "https://store.example.com",
    "physicalAddress": "123 Commerce St, Seattle, WA",
    "latitude": 47.6062,
    "longitude": -122.3321
  }
  ```
- **Validation Rules:**
  - `storeName`: Not blank, max 255 chars
  - `webAddress`: Max 100 chars (optional, but at least one address required)
  - `physicalAddress`: Max 512 chars (optional, but at least one address required)
  - `latitude`: Between -90.0 and +90.0 (must be paired with longitude)
  - `longitude`: Between -180.0 and +180.0 (must be paired with latitude)
- **Success Response:**
  - **Status:** `201 Created`
  - **Header:** `Location: /api/stores/{id}`
  - **Body:**
    ```json
    {
      "id": 1
    }
    ```
- **Error Responses:**
  - `400 Bad Request` (Validation error or missing address invariant)
  - `409 Conflict` (Store name already exists)

---

#### 2. Get Store by ID
- **Method / Path:** `GET /api/stores/{id}`
- **Description:** Retrieves store details by unique identifier.
- **Path Variable:** `Long id`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `StoreResponseDto`
    ```json
    {
      "id": 1,
      "storeName": "Main Flagship Store",
      "webAddress": "https://store.example.com",
      "physicalAddress": "123 Commerce St, Seattle, WA",
      "latitude": 47.6062,
      "longitude": -122.3321,
      "hasLogo": false,
      "logoFilename": null,
      "logoMimeType": null
    }
    ```
- **Error Responses:**
  - `404 Not Found` (Store does not exist)
  - `400 Bad Request` (Invalid ID format)

---

#### 3. Get Store by Name
- **Method / Path:** `GET /api/stores?name={name}`
- **Description:** Retrieves store details by unique store name.
- **Query Parameter:** `String name`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `StoreResponseDto`
    ```json
    {
      "id": 1,
      "storeName": "Main Flagship Store",
      "webAddress": "https://store.example.com",
      "physicalAddress": "123 Commerce St, Seattle, WA",
      "latitude": 47.6062,
      "longitude": -122.3321,
      "hasLogo": false,
      "logoFilename": null,
      "logoMimeType": null
    }
    ```
- **Error Responses:**
  - `404 Not Found` (Store with specified name does not exist)
  - `400 Bad Request` (Blank or invalid name parameter)

---

#### 4. List All Stores
- **Method / Path:** `GET /api/stores`
- **Description:** Retrieves all registered stores.
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `List<StoreResponseDto>`
    ```json
    [
      {
        "id": 1,
        "storeName": "Main Flagship Store",
        "webAddress": "https://store.example.com",
        "physicalAddress": "123 Commerce St, Seattle, WA",
        "latitude": 47.6062,
        "longitude": -122.3321,
        "hasLogo": true,
        "logoFilename": "flagship-logo.png",
        "logoMimeType": "image/png"
      }
    ]
    ```

---

#### 5. Upload / Update Store Logo
- **Method / Path:** `PUT /api/stores/{id}/logo`
- **Description:** Uploads or updates the binary logo file for a store.
- **Path Variable:** `Long id`
- **Content-Type:** `multipart/form-data`
- **Request Part:** `MultipartFile file` (image content)
- **Success Response:**
  - **Status:** `204 No Content`
- **Error Responses:**
  - `400 Bad Request` (Empty file or missing multipart file)
  - `404 Not Found` (Store does not exist)

---

#### 6. Download Store Logo
- **Method / Path:** `GET /api/stores/{id}/logo`
- **Description:** Downloads the binary store logo.
- **Path Variable:** `Long id`
- **Success Response:**
  - **Status:** `200 OK`
  - **Header:** `Content-Type: <mime-type>`
  - **Body:** Raw binary byte stream
- **Error Responses:**
  - `404 Not Found` (Store does not exist or store has no logo attached)

---

#### 7. Remove Store Logo
- **Method / Path:** `DELETE /api/stores/{id}/logo`
- **Description:** Removes any attached logo from the store.
- **Path Variable:** `Long id`
- **Success Response:**
  - **Status:** `204 No Content`
- **Error Responses:**
  - `404 Not Found` (Store does not exist)

---

### Category 2: Inventory Stock REST Endpoints (`/api/inventory`)

#### 8. Initialize Inventory
- **Method / Path:** `POST /api/inventory`
- **Description:** Initializes product stock tracking for a store and product pair.
- **Request Body:** `InitializeInventoryRequest`
  ```json
  {
    "storeId": 1,
    "productId": 100,
    "initialStock": 50
  }
  ```
- **Validation Rules:**
  - `storeId`: Not null, positive (> 0)
  - `productId`: Not null, positive (> 0)
  - `initialStock`: >= 0
- **Success Response:**
  - **Status:** `201 Created`
  - **Header:** `Location: /api/inventory/{id}`
  - **Body:**
    ```json
    {
      "id": 10
    }
    ```
- **Error Responses:**
  - `400 Bad Request` (Validation error)
  - `404 Not Found` (Store does not exist)
  - `409 Conflict` (Inventory already exists for store and product)

---

#### 9. Get Inventory by ID
- **Method / Path:** `GET /api/inventory/{id}`
- **Description:** Retrieves inventory stock record by unique ID.
- **Path Variable:** `Long id`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `InventoryResponseDto`
    ```json
    {
      "id": 10,
      "storeId": 1,
      "productId": 100,
      "productInventory": 50
    }
    ```
- **Error Responses:**
  - `404 Not Found` (Inventory record does not exist)
  - `400 Bad Request` (Invalid ID format)

---

#### 10. Get / Query Inventory
- **Method / Path:**
  - `GET /api/inventory?storeId={storeId}&productId={productId}` (Get single inventory record)
  - `GET /api/inventory?storeId={storeId}` (List all inventory records for store)
  - `GET /api/inventory?productId={productId}` (List all inventory records for product)
- **Description:** Queries inventory stock records by store, product, or specific combination.
- **Success Response:**
  - Single record: `200 OK` with `InventoryResponseDto`
  - List records: `200 OK` with `List<InventoryResponseDto>`
- **Error Responses:**
  - `404 Not Found` (Specific store-product inventory not found)
  - `400 Bad Request` (No valid query parameters provided)

---

#### 11. Replenish Stock
- **Method / Path:** `POST /api/inventory/replenish`
- **Description:** Increases the available stock quantity for a store and product and returns the updated stock level.
- **Request Body:** `ReplenishStockRequest`
  ```json
  {
    "storeId": 1,
    "productId": 100,
    "quantity": 25
  }
  ```
- **Validation Rules:**
  - `storeId`: Not null, positive (> 0)
  - `productId`: Not null, positive (> 0)
  - `quantity`: Not null, positive (> 0)
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `StockOperationResponseDto`
    ```json
    {
      "storeId": 1,
      "productId": 100,
      "quantity": 25,
      "availableStock": 75
    }
    ```
- **Error Responses:**
  - `400 Bad Request` (Validation error)
  - `404 Not Found` (Inventory record not found)

---

#### 12. Reduce Stock
- **Method / Path:** `POST /api/inventory/reduce`
- **Description:** Reduces available stock quantity upon order allocation/fulfillment and returns the updated stock level.
- **Request Body:** `ReduceStockRequest`
  ```json
  {
    "storeId": 1,
    "productId": 100,
    "quantity": 5
  }
  ```
- **Validation Rules:**
  - `storeId`: Not null, positive (> 0)
  - `productId`: Not null, positive (> 0)
  - `quantity`: Not null, positive (> 0)
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `StockOperationResponseDto`
    ```json
    {
      "storeId": 1,
      "productId": 100,
      "quantity": 5,
      "availableStock": 70
    }
    ```
- **Error Responses:**
  - `400 Bad Request` (Validation error)
  - `404 Not Found` (Inventory record not found)
  - `409 Conflict` (Insufficient stock available)

---

#### 13. Check Stock Availability
- **Method / Path:** `GET /api/inventory/availability?storeId={storeId}&productId={productId}&quantity={quantity}`
- **Description:** Verifies if a requested quantity of product is in stock at a store.
- **Query Parameters:**
  - `Long storeId`
  - `Long productId`
  - `int quantity`
- **Success Response:**
  - **Status:** `200 OK`
  - **Body:** `StockAvailabilityResponseDto`
    ```json
    {
      "storeId": 1,
      "productId": 100,
      "quantity": 10,
      "available": true
    }
    ```
- **Error Responses:**
  - `400 Bad Request` (Missing/invalid query parameters)
  - `404 Not Found` (Inventory record not found)

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Store REST Endpoints** | | | |
| 1.1 - Create Store | 🟢 Done | ✅ `should_create_store_successfully()`<br>✅ `should_return_400_when_store_payload_is_invalid()`<br>✅ `should_return_409_when_store_name_already_exists()` | `StoreController.createStore(...)` |
| 1.2 - Get Store by ID | 🟢 Done | ✅ `should_get_store_by_id_successfully()`<br>✅ `should_return_404_when_store_not_found_by_id()` | `StoreController.getStoreById(...)` |
| 1.3 - Get Store by Name | 🟢 Done | ✅ `should_get_store_by_name_successfully()`<br>✅ `should_return_404_when_store_not_found_by_name()` | `StoreController.getStoreByName(...)` |
| 1.4 - List All Stores | 🟢 Done | ✅ `should_list_all_stores_successfully()` | `StoreController.getAllStores()` |
| 1.5 - Upload Store Logo | 🟢 Done | ✅ `should_upload_store_logo_successfully()`<br>✅ `should_return_404_when_uploading_logo_for_non_existent_store()` | `StoreController.uploadLogo(...)` |
| 1.6 - Download Store Logo | 🟢 Done | ✅ `should_download_store_logo_successfully()`<br>✅ `should_return_404_when_downloading_logo_from_non_existent_store()`<br>✅ `should_return_404_when_store_has_no_logo()` | `StoreController.downloadLogo(...)` |
| 1.7 - Remove Store Logo | 🟢 Done | ✅ `should_remove_store_logo_successfully()`<br>✅ `should_return_404_when_removing_logo_for_non_existent_store()` | `StoreController.removeLogo(...)` |
| **Category 2: Inventory Stock REST Endpoints** | | | |
| 2.1 - Initialize Inventory | 🟢 Done | ✅ `should_initialize_inventory_successfully()`<br>✅ `should_return_400_when_inventory_payload_is_invalid()`<br>✅ `should_return_404_when_store_not_found_for_initialization()`<br>✅ `should_return_409_when_inventory_already_exists()` | `InventoryController.initializeInventory(...)` |
| 2.2 - Get Inventory by ID | 🟢 Done | ✅ `should_get_inventory_by_id_successfully()`<br>✅ `should_return_404_when_inventory_not_found_by_id()` | `InventoryController.getInventoryById(...)` |
| 2.3 - Query Inventory (Store / Product) | 🟢 Done | ✅ `should_get_inventory_by_store_and_product()`<br>✅ `should_list_inventory_by_store()`<br>✅ `should_list_inventory_by_product()`<br>✅ `should_return_404_when_store_and_product_inventory_not_found()` | `InventoryController.getInventory(...)` |
| 2.4 - Replenish Stock | 🟢 Done | ✅ `should_replenish_stock_successfully()`<br>✅ `should_return_400_when_replenish_payload_is_invalid()`<br>✅ `should_return_404_when_replenishing_non_existent_inventory()` | `InventoryController.replenishStock(...)` |
| 2.5 - Reduce Stock | 🟢 Done | ✅ `should_reduce_stock_successfully()`<br>✅ `should_return_400_when_reduce_payload_is_invalid()`<br>✅ `should_return_404_when_reducing_non_existent_inventory()`<br>✅ `should_return_409_when_reducing_insufficient_stock()` | `InventoryController.reduceStock(...)` |
| 2.6 - Check Stock Availability | 🟢 Done | ✅ `should_check_stock_availability_successfully()`<br>✅ `should_return_404_when_checking_availability_for_non_existent_inventory()` | `InventoryController.checkAvailability(...)` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*
// ... existing code ...

---

## Test Strategy (API Slice Tests)

- **Test Slice:** `@WebMvcTest({StoreController.class, InventoryController.class})` using `MockMvc`.
- **Global Error Handler:** `@Import(GlobalExceptionHandler.class)`.
- **Mocking:** Application layer services mocked via `@MockitoBean` (`StoreApplicationService`, `InventoryApplicationService`).
- **Payload Verification:** Request payload validation, header verification (`Location`, `Content-Type`), JSON response body assertions, and HTTP status codes.

---

## Related Documentation

- [Inventory Domain Business Rules](inventory-domain.md)
- [Inventory Application Layer](inventory-application.md)
- [Inventory Infrastructure Layer](inventory-infrastructure.md)