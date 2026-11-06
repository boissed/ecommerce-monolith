# Product Aggregate - Business Rules

**Bounded Context:** Product Catalog  
**Aggregate Root:** Product
---

## Overview

The Product aggregate represents a catalog item available for sale in the e-commerce system.
It encapsulates product details, pricing, metadata (JSON attributes), and media representation (image details), mapping directly to the Oracle `PRODUCTS` table.

---

## Database Schema Mapping (`PRODUCTS`)

| Column Name | DB Type | Domain Representation | Nullable | Description |
| :--- | :--- | :--- | :--- | :--- |
| `PRODUCT_ID` | `NUMBER` | `ProductId` | PK (Auto) | Unique product identifier (Shared Kernel) |
| `PRODUCT_NAME` | `VARCHAR2(255)` | `String` / `ProductName` | NO | Display name of the product |
| `UNIT_PRICE` | `NUMBER(10,2)` | `Money` | YES (or > 0) | Unit selling price (Shared Kernel) |
| `PRODUCT_DETAILS` | `BLOB` (JSON check) | `ProductDetails` (VO) | YES | Arbitrary JSON metadata/attributes |
| `PRODUCT_IMAGE` | `BLOB` | `ProductImage` (VO) | YES | Binary image payload |
| `IMAGE_MIME_TYPE` | `VARCHAR2(512)` | Part of `ProductImage` | YES | MIME type (e.g. `image/png`, `image/jpeg`) |
| `IMAGE_FILENAME` | `VARCHAR2(512)` | Part of `ProductImage` | YES | Original file name |
| `IMAGE_CHARSET` | `VARCHAR2(512)` | Part of `ProductImage` | YES | Character set if applicable |
| `IMAGE_LAST_UPDATED`| `DATE` | Part of `ProductImage` | YES | Image upload / last modification timestamp |

---

## Business Rules

### Category 1: Product Creation & Identity

#### Rule 1.1: Valid Product Creation
**As a** catalog manager  
**I want to** create a product with a valid name and price  
**So that** it becomes available in the catalog

- ✅ Product can be created with or without an existing ID (for newly created entities)
- ✅ Product name and unit price are set
- ✅ Optional details and image default to empty/null

**Test:** `should_create_product_with_valid_attributes()`

---

#### Rule 1.2: Product Name Invariant
**As a** system  
**I want to** reject blank or excessively long product names  
**So that** catalog display integrity is maintained

- ❌ Product name cannot be null or blank
- ❌ Product name cannot exceed 255 characters
- ❌ Throws `ProductValidationException` (or `IllegalArgumentException`)

**Test:** `should_throw_exception_when_product_name_is_invalid()`

---

#### Rule 1.3: Unit Price Invariant
**As a** system  
**I want to** reject null or negative unit prices on creation  
**So that** we don't sell products with invalid pricing

- ❌ Unit price cannot be null
- ❌ Enforced by `Money` value object (must be non-negative)
- ❌ Throws `ProductValidationException` (or `IllegalArgumentException`)

**Test:** `should_throw_exception_when_unit_price_is_null()`

---

### Category 2: Price & Details Management

#### Rule 2.1: Update Product Price
**As a** catalog manager  
**I want to** update the unit price of a product  
**So that** pricing reflects current market rates

- ✅ Price is updated to new valid `Money` value
- ✅ If new price equals current price, operation is idempotent
- ❌ Null price is rejected

**Test:** `should_update_product_price()`

---

#### Rule 2.2: Update Product Details (JSON Metadata)
**As a** catalog manager  
**I want to** attach or update JSON-based product specifications  
**So that** arbitrary product attributes can be stored

- ✅ Accepts valid JSON string or structured `ProductDetails`
- ❌ Throws exception if JSON payload is malformed or invalid

**Test:** `should_update_product_details()`

---

### Category 3: Product Image Management

#### Rule 3.1: Attach Product Image
**As a** catalog manager  
**I want to** attach image data and metadata to a product  
**So that** customers can see product visual representation

- ✅ Accepts byte array, filename, mime type, charset, and timestamp
- ✅ Updates image metadata atomically via `ProductImage` value object

**Test:** `should_attach_product_image()`

---

#### Rule 3.2: Remove Product Image
**As a** catalog manager  
**I want to** remove an existing product image  
**So that** obsolete or incorrect images are cleared

- ✅ Resets all image-related fields to null

**Test:** `should_remove_product_image()`

---

## Domain Events

### ProductCreatedEvent
**Triggered when:** A new product is created  
**Contains:** `productId`, `productName`, `unitPrice`, `createdAt`

### ProductPriceChangedEvent
**Triggered when:** An existing product's unit price is updated  
**Contains:** `productId`, `oldPrice`, `newPrice`, `changedAt`

---

## Invariants (Always True)

1. `ProductId` is non-null when retrieved from persistence.
2. `productName` is never null or blank and ≤ 255 characters.
3. `unitPrice` is never null and must be non-negative (enforced by `Money`).
4. `productDetails` must conform to valid JSON format when present.

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Store Aggregate Invariants** | | | |
| 1.1 - Valid Store Creation & Reconstitution | 🟢 Done | ✅ `should_create_store_with_valid_attributes()`<br>✅ `should_create_store_with_pre_assigned_id()`<br>✅ `should_reconstitute_store()`<br>✅ `should_throw_exception_when_reconstituting_store_with_null_id()` | `Store.create(...)`<br>`Store.reconstitute(...)` |
| 1.2 - Store Name Invariant | 🟢 Done | ✅ `should_throw_exception_when_store_name_is_blank()`<br>✅ `should_throw_exception_when_store_name_exceeds_max_length()` | `Store` validation |
| 1.3 - Address Invariant | 🟢 Done | ✅ `should_create_store_with_only_web_address()`<br>✅ `should_create_store_with_only_physical_address()`<br>✅ `should_throw_exception_when_store_has_no_address()`<br>✅ `should_throw_exception_when_web_address_exceeds_max_length()`<br>✅ `should_throw_exception_when_physical_address_exceeds_max_length()` | `Store` address validation |
| 1.4 - Geographic Coordinates Invariant | 🟢 Done | ✅ `should_throw_exception_when_only_latitude_is_provided()`<br>✅ `should_throw_exception_when_only_longitude_is_provided()`<br>✅ `should_throw_exception_when_latitude_is_out_of_range()`<br>✅ `should_throw_exception_when_longitude_is_out_of_range()` | `Store` coordinate validation |
| 1.5 - Logo Management | 🟢 Done | ✅ `should_attach_store_logo()`<br>✅ `should_throw_exception_when_attaching_null_logo()`<br>✅ `should_remove_store_logo()` | `Store.attachLogo(...)`<br>`Store.removeLogo()` |
| **Category 2: Inventory Aggregate Invariants** | | | |
| 2.1 - Valid Inventory Creation | 🔴 TODO | ⬜ `should_create_inventory_with_valid_attributes()`<br>⬜ `should_reconstitute_inventory()`<br>⬜ `should_throw_exception_when_creating_inventory_with_null_store_or_product()`<br>⬜ `should_throw_exception_when_initial_stock_is_negative()` | `Inventory.create(...)`<br>`Inventory.reconstitute(...)` |
| 2.2 - Stock Replenishment | 🔴 TODO | ⬜ `should_replenish_stock_successfully()`<br>⬜ `should_throw_exception_when_replenishing_with_null_quantity()` | `Inventory.replenishStock(...)` |
| 2.3 - Stock Reduction | 🔴 TODO | ⬜ `should_reduce_stock_successfully()`<br>⬜ `should_throw_insufficient_stock_exception_when_reducing_more_than_available()`<br>⬜ `should_throw_exception_when_reducing_with_null_quantity()` | `Inventory.reduceStock(...)` |
| 2.4 - Stock Availability Check | 🔴 TODO | ⬜ `should_check_stock_availability_correctly()` | `Inventory.isAvailable(...)` |
| **Category 3: Identity & Equality** | | | |
| 3.1 - Aggregate Equality | 🔴 TODO | ⬜ `should_verify_store_equality()`<br>⬜ `should_verify_inventory_equality()` | `Store.equals()`, `Inventory.equals()` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Related Documentation
- [Product Application Layer](product-application.md) *(Upcoming)*
- [Product Infrastructure Layer](product-infrastructure.md) *(Upcoming)*
- [Product API Layer](product-api.md) *(Upcoming)*