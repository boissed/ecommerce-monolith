# Product API Layer - REST Endpoints Specification

**Bounded Context:** Product Catalog  
**Layer:** API Layer (REST / Web MVC)  
**Status:** In Development

---

## Overview

The Product API Layer exposes RESTful endpoints for creating products, retrieving product details, updating pricing and specification metadata, and uploading product images. It communicates directly with `ProductApplicationService`, validates incoming payloads via Jakarta Validation (`jakarta.validation`), and handles exception translation into RFC 7807 Problem Details via `GlobalExceptionHandler`.

---

## REST Endpoints Overview

| Operation | HTTP Method | Endpoint | Success Status | Request Body / Multipart | Response Body |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Create Product** | `POST` | `/api/products` | `201 Created` | `CreateProductRequest` | `ProductIdResponse` + `Location` header |
| **Get Product Details** | `GET` | `/api/products/{id}` | `200 OK` | None | `ProductResponse` |
| **Update Price** | `PATCH` | `/api/products/{id}/price` | `204 No Content` | `UpdateProductPriceRequest` | None |
| **Update Details** | `PUT` | `/api/products/{id}/details` | `204 No Content` | `UpdateProductDetailsRequest` | None |
| **Upload Product Image** | `POST` | `/api/products/{id}/image` | `204 No Content` | `multipart/form-data` (`file`) | None |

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
| `MissingServletRequestPartException` | `400 Bad Request` | Bad Request | Missing multipart file |


## Implementation Status

| Step | Test Case | Target Component | Status |
| :--- | :--- | :--- | :--- |
| **API-1** | `should_return_201_when_create_product_is_valid()` | `ProductController.createProduct` | 🟢 Done |
| **API-2** | `should_return_400_when_create_product_request_is_invalid()` | Validation Handler / Request DTO | 🟢 Done |
| **API-3** | `should_return_200_and_product_details_when_product_exists()` | `ProductController.getProduct` | 🟢 Done |
| **API-4** | `should_return_404_when_product_not_found()` | Exception Advice (`ProductNotFoundException`) | 🟢 Done |
| **API-5** | `should_return_204_when_changing_product_price()` | `ProductController.changePrice` | 🟢 Done |
| **API-6** | `should_return_400_when_change_price_request_is_invalid()` | Validation Handler / Request DTO | 🔴 TODO |
| **API-7** | `should_return_204_when_updating_product_details()` | `ProductController.updateDetails` | 🔴 TODO |
| **API-8** | `should_return_204_when_uploading_product_image()` | `ProductController.attachImage` | 🔴 TODO |
| **API-9** | `should_return_400_when_domain_validation_fails()` | Exception Advice (`ProductValidationException`) | 🔴 TODO |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

## Related Documentation
- [Product Domain Rules](product-domain.md)
- [Product Application Layer](product-application.md)
- [Product Infrastructure Layer](product-infrastructure.md)