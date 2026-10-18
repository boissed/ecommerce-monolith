# Product Application Layer - Use Cases

**Bounded Context:** Product Catalog  
**Layer:** Application Layer  
**Last Updated:** 2026-10-17  
**Status:** In Development

---

## Overview

The Product Application Layer coordinates use cases for product catalog management and fulfills cross-context query contracts needed by other bounded contexts (e.g., `order`). It acts as the boundary between external delivery mechanisms (REST controllers) and the internal domain model.

---

## Application Layer Responsibilities

- **Use Case Orchestration**: Manages creation, modification, media attachment, and retrieval flows.
- **Cross-Context Contract Fulfillment**: Implements `ProductService` for batch lookups (prices and names).
- **Transaction Management**: Defines transactional boundaries for catalog state changes.
- **Data Transformation**: Converts incoming Commands and Queries to domain calls, and maps domain entities into response DTOs.
- **Application Validation**: Validates application-specific constraints prior to domain execution.

---

## Use Cases

### UC-1: Create Product

**Description:** Catalog manager creates a new product with pricing and optional details metadata.

**Command:**
```java
CreateProductCommand {
    String name
    Money unitPrice
    String detailsJson (optional)
}
```
**Query Result:**
```java
ProductId productId
```

**Flow:**
1. Receive `CreateProductCommand`.
2. Instantiate domain entity `Product.create(name, unitPrice)`.
3. If `detailsJson` is present and non-blank, create and attach `ProductDetails`.
4. Persist product via `ProductRepository.save(product)`.
5. Return generated `ProductId`.

**Exception Scenarios:**
- `ProductValidationException` if name, price, or details JSON are invalid.

### UC-2: Get Product by ID

**Description:** Retrieves full product details including image metadata flag and specification attributes.

**Query:**

```java
GetProductQuery {
    ProductId productId
}
```
**Query Result:**

```java
ProductResponse {
    ProductId id
    String name
    Money unitPrice
    String detailsJson
    boolean hasImage
    String imageFilename
    String imageMimeType
}
```
**Flow:**
1. Receive `GetProductQuery`.
2. Load product from `ProductRepository.findById(productId)`.
3. If not found, throw `ProductNotFoundException`.
4. Map `Product` domain aggregate to `ProductResponse` DTO and return.

**Exception Scenarios:**
- `ProductNotFoundException` if product with specified ID does not exist.

### UC-3: Update Product Price

**Description:**  Catalog manager changes the price of an existing product.

**Command:**

```java
UpdateProductPriceCommand {
    ProductId productId
    Money newPrice
}
```
**Query Result:**
```java
void
```
**Flow:**
1. Receive `UpdateProductPriceCommand`.
2. Load product from `ProductRepository.findById(productId)`.
3. throw `ProductNotFoundException` if missing.
4. Call domain logic: `product.changePrice(newPrice)`.
5. Save updated product via `ProductRepository.save(product)`.

**Exception Scenarios:**
- `ProductNotFoundException` if product not found.
- `ProductValidationException` if price is invalid or null.

### UC-4: Update Product Details
**Description:** Catalog manager updates or clears JSON attributes for a product.

**Command:**
```java
UpdateProductDetailsCommand {
    ProductId productId
    String detailsJson (nullable)
}
```
**Query Result:**

```java
void
```
**Flow:**
1. Receive `UpdateProductDetailsCommand`.
2. Load product from repository.
3. If `detailsJson` is provided, create `ProductDetails(detailsJson)`; if null, clear details.
4. Call domain logic: `product.updateDetails(details)`.
5. Save updated product.

**Exception Scenarios:**
- `ProductNotFoundException` if product not found.
- `ProductValidationException` if JSON payload is malformed.

### UC-5: Attach Product Image
**Description:** Catalog manager uploads image content and metadata for a product.

**Command:**

```java
AttachProductImageCommand {
    ProductId productId
    byte[] content
    String mimeType
    String filename
    String charset
}
```
**Query Result:**
```java
void
```
**Flow:**
1. Receive `AttachProductImageCommand`.
2. Load product from repository.
3. Construct `ProductImage.of(content, mimeType, filename, charset)`.
4. Call domain logic: `product.attachImage(productImage)`.
5. Save updated product.

**Exception Scenarios:**
- `ProductNotFoundException` if product not found.
- `ProductValidationException` if image binary or metadata is invalid.

### UC-6: Cross-Context Queries (Order Integration)

**Description:** Fulfills ProductService interface for bulk item pricing and naming queries from the Order bounded context.

**Queries:**
- `getProductPrices(List<ProductId> productIds) -> Map<ProductId, Money>`
- `getProductNames(List<ProductId> productIds) -> Map<ProductId, String>`

**Flow:**
1. Query repository for all matching product IDs via ProductRepository.findAllById(productIds).
2. Collect and return mapped Key-Value pairs (ProductId -> Money / String).

### Application Service Interface

```java
 public interface ProductApplicationServiceContract {
    // Commands
    ProductId createProduct(CreateProductCommand command);
    void updateProductPrice(UpdateProductPriceCommand command);
    void updateProductDetails(UpdateProductDetailsCommand command);
    void attachProductImage(AttachProductImageCommand command);

    // Queries
    ProductResponse getProduct(GetProductQuery query);
}
```
(Note: Cross-context queries are exposed via ProductService interface)

## Implementation Status

| Use Case | Status | Service Method | Domain Logic | Application Tests |
|:---|:---|:---|:---|:---|
| UC-1: Create Product | 🔴 TODO | `createProduct()` | `Product.create()` | 🔴 TODO |
| UC-2: Get Product by ID | 🔴 TODO | `getProduct()` | Repository Read | 🔴 TODO |
| UC-3: Change Product Price | 🔴 TODO | `changeProductPrice()` | `Product.changePrice()` | 🔴 TODO |
| UC-4: Update Product Details | 🔴 TODO | `updateProductDetails()` | `Product.updateDetails()` | 🔴 TODO |
| UC-5: Attach Product Image | 🔴 TODO | `attachProductImage()` | `Product.attachImage()` | 🔴 TODO |
| UC-6: Cross-Context Queries | 🔴 TODO | `getProductPrices()`, `getProductNames()` | Repository Batch Read | 🔴 TODO |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

## Related Documentation
- [Product Domain Business Rules](product-domain.md)
- [Product Infrastructure Layer](product-infrastructure.md) *(Upcoming)*
- [Product API Layer](product-api.md) *(Upcoming)*