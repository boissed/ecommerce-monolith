# Product API Layer - REST Endpoints Specification

**Bounded Context:** Product Catalog  
**Layer:** API Layer (REST / Web MVC)  

---

## Overview

The Product API Layer exposes RESTful endpoints for creating products, retrieving product details, updating pricing and specification metadata, and uploading product images. It communicates directly with `ProductApplicationService`, validates incoming payloads via Jakarta Validation (`jakarta.validation`), and handles exception translation into RFC 7807 Problem Details via `GlobalExceptionHandler`.

---

## API Layer Responsibilities

- **REST Controller Mapping:**
  - `ProductController` mounted under `/api/products`
- **Request Validation:** Enforce syntactic and boundary validation on incoming payloads using Jakarta Validation constraints (`@Valid`, `@NotBlank`, `@NotNull`, `@Positive`, `@Size`).
- **Application Coordination:** Delegate use cases to `ProductApplicationService` via commands (`CreateProductCommand`, `ChangeProductPriceCommand`, `UpdateProductDetailsCommand`, `AttachProductImageCommand`) and queries (`GetProductQuery`).
- **Multipart Media Ingestion:** Receive `multipart/form-data` uploads, extract binary payload, MIME type, filename, and character set, and map them to domain commands.
- **Response Serialization:** Return clean DTO projections (`ProductIdResponse`, `ProductDetailsResponse`), response headers (`Location`, `Content-Type`), and HTTP status codes (`201 Created`, `200 OK`, `204 No Content`).
- **Exception & Error Handling:** Map domain and application exceptions into standardized RFC 7807 `ProblemDetail` responses:
  - `ProductNotFoundException` -> `404 Not Found`
  - `ProductValidationException` -> `400 Bad Request`
  - `MethodArgumentNotValidException`, `IllegalArgumentException` -> `400 Bad Request`

---

## Contracts & Payloads

### 1. Create Product (`POST /api/products`)
- **Request Body (`CreateProductRequest`):**
  ```json
  {
    "name": "Wireless Mechanical Keyboard",
    "unitPrice": 129.99,
    "detailsJson": "{\"switch\":\"tactile\",\"connectivity\":\"bluetooth\"}"
  }
  ```
- **Validation Rules:**
    - `name`: `@NotBlank`, `@Size(max = 255)`
    - `unitPrice`: `@NotNull`, `@Positive`
    - `detailsJson`: Optional string (JSON format validated at domain layer)
- **Response Header:** `Location: /api/products/{id}`
- **Response Body (`ProductIdResponse`):**
  ```json
  {
    "productId": 1001
  }
  ```

---

### 2. Get Product Details (`GET /api/products/{id}`)
- **Response Body (`ProductResponse`):**
  ```json
  {
    "id": 1001,
    "name": "Wireless Mechanical Keyboard",
    "unitPrice": 129.99,
    "detailsJson": "{\"switch\":\"tactile\",\"connectivity\":\"bluetooth\"}",
    "hasImage": true,
    "imageFilename": "keyboard.png",
    "imageMimeType": "image/png"
  }
  ```

---

### 3. Update Price (`PATCH /api/products/{id}/price`)
- **Request Body (`UpdateProductPriceRequest`):**
  ```json
  {
    "unitPrice": 119.99
  }
  ```
- **Validation Rules:**
    - `unitPrice`: `@NotNull`, `@Positive`
- **Response:** `204 No Content`

---

### 4. Update Details (`PUT /api/products/{id}/details`)
- **Request Body (`UpdateProductDetailsRequest`):**
  ```json
  {
    "detailsJson": "{\"switch\":\"linear\",\"connectivity\":\"wireless\"}"
  }
  ```
- **Response:** `204 No Content`

---

### 5. Upload Product Image (`POST /api/products/{id}/image`)
- **Headers:** `Content-Type: multipart/form-data`
- **Request Parameters / Form Data:**
    - `file`: `MultipartFile` (required binary payload representing the image)
- **Response:**
    - Status: `204 No Content`
    - Body: None (Empty)`
---

## Error Handling (RFC 7807 Problem Details)

All errors return `application/problem+json`:

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Product with ID 9999 not found",
  "instance": "/api/products/9999"
}
```

### Exception to HTTP Status Mapping

| Exception | HTTP Status Code | RFC 7807 Title | Description |
| :--- | :--- | :--- | :--- |
| `ProductNotFoundException` | `404 Not Found` | Not Found | Requested product was not found |
| `ProductValidationException` | `400 Bad Request` | Bad Request | Domain validation failure |
| `MethodArgumentNotValidException` | `400 Bad Request` | Bad Request | Request body validation failed |


## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Product Creation Endpoint** | | | |
| 1.1 - Create Product | 🟢 Done | ✅ `should_return_201_when_create_product_is_valid()`<br>✅ `should_return_400_when_name_is_blank()`<br>✅ `should_return_400_when_unit_price_is_null()`<br>✅ `should_return_400_when_unit_price_is_not_positive()` | `ProductController.createProduct(...)` |
| **Category 2: Product Retrieval Endpoint** | | | |
| 2.1 - Get Product by ID | 🟢 Done | ✅ `should_return_200_and_product_details_when_product_exists()`<br>✅ `should_return_404_when_product_not_found()` | `ProductController.getProduct(...)` |
| **Category 3: Product Pricing & Details Management Endpoints** | | | |
| 3.1 - Change Product Price | 🟢 Done | ✅ `should_return_204_when_changing_product_price()`<br>✅ `should_return_400_when_unit_price_is_null()`<br>✅ `should_return_400_when_unit_price_is_not_positive()` | `ProductController.changePrice(...)` |
| 3.2 - Update Product Details | 🟢 Done | ✅ `should_return_204_when_updating_product_details()`<br>✅ `should_return_204_when_clearing_product_details()`<br>✅ `should_return_400_when_domain_validation_fails()` | `ProductController.updateDetails(...)` |
| **Category 4: Product Image Management Endpoint** | | | |
| 4.1 - Attach Product Image | 🟢 Done | ✅ `should_return_204_when_uploading_product_image()` | `ProductController.attachImage(...)` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

## Related Documentation
- [Product Domain Rules](product-domain.md)
- [Product Application Layer](product-application.md)
- [Product Infrastructure Layer](product-infrastructure.md)