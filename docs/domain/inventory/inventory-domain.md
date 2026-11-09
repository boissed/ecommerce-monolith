# Inventory & Store Aggregates - Business Rules

**Bounded Context:** Inventory  
**Aggregates:** Store, Inventory
---

## Overview

The Inventory bounded context is responsible for managing physical and digital store locations as well as tracking product stock levels across those stores. It maps directly to the Oracle `STORES` and `INVENTORY` tables.

---

## Database Schema Mapping

### `STORES` Table

| Column Name | DB Type | Domain Representation | Nullable | Description |
| :--- | :--- | :--- | :--- | :--- |
| `STORE_ID` | `NUMBER` | `StoreId` (VO) | PK (Auto) | Unique store identifier |
| `STORE_NAME` | `VARCHAR2(255)` | `String` | NO (Unique) | Unique display name of the store |
| `WEB_ADDRESS` | `VARCHAR2(100)` | `String` / `WebAddress` | YES* | Store website URL (*at least one address required) |
| `PHYSICAL_ADDRESS` | `VARCHAR2(512)` | `String` / `PhysicalAddress` | YES* | Physical location address (*at least one address required) |
| `LATITUDE` | `NUMBER(9,6)` | `BigDecimal` / `Coordinates` | YES | Geographic latitude coordinate (-90 to +90) |
| `LONGITUDE` | `NUMBER(9,6)` | `BigDecimal` / `Coordinates` | YES | Geographic longitude coordinate (-180 to +180) |
| `LOGO` | `BLOB` | `StoreLogo` (VO) | YES | Binary logo content |
| `LOGO_MIME_TYPE` | `VARCHAR2(512)` | Part of `StoreLogo` | YES | MIME type (e.g. `image/png`) |
| `LOGO_FILENAME` | `VARCHAR2(512)` | Part of `StoreLogo` | YES | Original logo filename |
| `LOGO_CHARSET` | `VARCHAR2(512)` | Part of `StoreLogo` | YES | Character set if applicable |
| `LOGO_LAST_UPDATED` | `DATE` | Part of `StoreLogo` | YES | Logo last modification timestamp |

*Constraint:* `STORE_AT_LEAST_ONE_ADDRESS_C` (`web_address IS NOT NULL OR physical_address IS NOT NULL`)

### `INVENTORY` Table

| Column Name | DB Type | Domain Representation | Nullable | Description |
| :--- | :--- | :--- | :--- | :--- |
| `INVENTORY_ID` | `NUMBER` | `InventoryId` (VO) | PK (Auto) | Unique inventory record identifier |
| `STORE_ID` | `NUMBER` | `StoreId` (VO) | NO (FK) | Reference to `STORES` |
| `PRODUCT_ID` | `NUMBER` | `ProductId` (VO) | NO (FK) | Reference to `PRODUCTS` (Shared Kernel) |
| `PRODUCT_INVENTORY` | `NUMBER` | `int` / `StockLevel` | NO | Available stock quantity (non-negative) |

*Constraint:* `INVENTORY_STORE_PRODUCT_U` (Unique constraint on `STORE_ID` + `PRODUCT_ID`)

---

## Business Rules

### Category 1: Store Aggregate Invariants & Lifecycle

#### Rule 1.1: Valid Store Creation & Reconstitution
**As an** operations manager  
**I want to** create and register a store location  
**So that** inventory can be allocated and tracked for this location

- ✅ Store can be created without an ID (new entity) or with a pre-assigned `StoreId`
- ✅ Store can be reconstituted with an existing `StoreId`
- ❌ Reconstitution with null `StoreId` throws `StoreValidationException`

**Tests:**
- `should_create_store_with_valid_attributes()`
- `should_create_store_with_pre_assigned_id()`
- `should_reconstitute_store()`
- `should_throw_exception_when_reconstituting_store_with_null_id()`

---

#### Rule 1.2: Store Name Invariant
**As a** system  
**I want to** reject blank or excessively long store names  
**So that** store identification remains valid

- ❌ Store name cannot be null or blank
- ❌ Store name cannot exceed 255 characters
- ❌ Throws `StoreValidationException`

**Test:** `should_throw_exception_when_store_name_is_invalid()`

---

#### Rule 1.3: At Least One Address Invariant
**As a** system  
**I want to** require at least a web address or physical address for any store  
**So that** customers always have a way to access the store

- ✅ Store can have only a web address
- ✅ Store can have only a physical address
- ✅ Store can have both web and physical addresses
- ❌ Store with both web and physical addresses null/blank throws `StoreValidationException`
- ❌ Web address cannot exceed 100 characters
- ❌ Physical address cannot exceed 512 characters

**Test:** `should_throw_exception_when_store_has_no_address()`

---

#### Rule 1.4: Geographic Coordinates Invariant
**As a** system  
**I want to** ensure geographic coordinates are valid when provided  
**So that** store mapping data is accurate

- ✅ Coordinates are optional (can be null)
- ❌ Latitude must be between -90.0 and +90.0
- ❌ Longitude must be between -180.0 and +180.0
- ❌ If one coordinate is provided without the other, throws `StoreValidationException`

**Test:** `should_throw_exception_when_coordinates_are_invalid()`

---

#### Rule 1.5: Store Logo Management
**As an** operations manager  
**I want to** attach and remove a store logo  
**So that** store branding can be displayed and maintained

- ✅ Accepts byte array, filename, mime type, charset, and timestamp
- ✅ Updates logo metadata atomically via `StoreLogo` value object
- ✅ Allows clearing/removing the logo

**Tests:**
- `should_attach_store_logo()`
- `should_remove_store_logo()`

---

### Category 2: Inventory Aggregate Invariants & Stock Behaviors

#### Rule 2.1: Valid Inventory Creation & Reconstitution
**As an** inventory manager  
**I want to** initialize inventory tracking for a product at a store  
**So that** stock counts are accurately recorded

- ✅ Inventory can be created with `StoreId`, `ProductId`, and an initial non-negative stock count
- ✅ Inventory can be reconstituted with an existing `InventoryId`
- ❌ Creation with null `StoreId` throws `InventoryValidationException`
- ❌ Creation with null `ProductId` throws `InventoryValidationException`
- ❌ Initial stock quantity cannot be negative
- ❌ Reconstitution with null `InventoryId` throws `InventoryValidationException`

**Tests:**
- `should_create_inventory_with_valid_attributes()`
- `should_reconstitute_inventory()`
- `should_throw_exception_when_creating_inventory_with_null_store_or_product()`
- `should_throw_exception_when_initial_stock_is_negative()`

---

#### Rule 2.2: Stock Replenishment (Addition)
**As an** inventory manager  
**I want to** replenish stock for a product at a store  
**So that** available inventory reflects newly received stock

- ✅ Stock increases by the replenished `Quantity`
- ❌ Replenishing with null quantity throws `InventoryValidationException`

**Tests:**
- `should_replenish_stock_successfully()`
- `should_throw_exception_when_replenishing_with_null_quantity()`

---

#### Rule 2.3: Stock Reduction / Allocation
**As an** order fulfillment system  
**I want to** reduce stock when items are purchased  
**So that** available inventory prevents overselling

- ✅ Stock decreases by the requested `Quantity` when sufficient stock is available
- ❌ Requesting more stock than available throws `InsufficientStockException`
- ❌ Stock level cannot drop below 0
- ❌ Reducing with null quantity throws `InventoryValidationException`

**Tests:**
- `should_reduce_stock_successfully()`
- `should_throw_insufficient_stock_exception_when_reducing_more_than_available()`
- `should_throw_exception_when_reducing_with_null_quantity()`

---

#### Rule 2.4: Stock Availability Verification
**As an** ordering service  
**I want to** verify if a specific quantity is available in stock  
**So that** orders can be validated before checkout

- ✅ Returns `true` if current stock >= requested quantity
- ✅ Returns `false` if current stock < requested quantity

**Test:** `should_check_stock_availability_correctly()`

---

### Category 3: Identity & Equality

#### Rule 3.1: Aggregate Equality
**As a** system  
**I want** aggregate equality and hashcode based on unique domain IDs  
**So that** entities representing the same identity are treated as equal

- ✅ `Store` equality is based on `StoreId`
- ✅ `Inventory` equality is based on `InventoryId`

**Tests:**
- `should_verify_store_equality()`
- `should_verify_inventory_equality()`

---

## Domain Events

### StockReplenishedEvent
**Triggered when:** Stock quantity is replenished/added to an inventory record  
**Contains:** `storeId`, `productId`, `quantity`, `newStockLevel`, `occurredAt`

### StockReducedEvent
**Triggered when:** Stock quantity is allocated/reduced from an inventory record  
**Contains:** `storeId`, `productId`, `quantity`, `newStockLevel`, `occurredAt`

---

## Invariants (Always True)

1. `StoreId` and `InventoryId` are non-null when retrieved from persistence.
2. `Store.storeName` is never null or blank and ≤ 255 characters.
3. `Store` must have at least one valid address (`webAddress` or `physicalAddress`).
4. `Store` coordinates, when present, must fall within valid geographical ranges.
5. `Inventory.storeId` and `Inventory.productId` are never null.
6. `Inventory.productInventory` is always ≥ 0 (no negative stock allowed).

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
| 2.1 - Valid Inventory Creation | 🟢 Done | ✅ `should_create_inventory_with_valid_attributes()`<br>✅ `should_create_inventory_with_pre_assigned_id()`<br>✅ `should_reconstitute_inventory()`<br>✅ `should_throw_exception_when_reconstituting_with_null_id()`<br>✅ `should_throw_exception_when_store_id_is_null()`<br>✅ `should_throw_exception_when_product_id_is_null()`<br>✅ `should_throw_exception_when_initial_stock_is_negative()` | `Inventory.create(...)`<br>`Inventory.reconstitute(...)` |
| 2.2 - Stock Replenishment | 🟢 Done | ✅ `should_replenish_stock_successfully()`<br>✅ `should_throw_exception_when_replenishing_with_null_quantity()` | `Inventory.replenishStock(...)` |
| 2.3 - Stock Reduction | 🟢 Done | ✅ `should_reduce_stock_successfully()`<br>✅ `should_throw_insufficient_stock_exception_when_reducing_more_than_available()`<br>✅ `should_throw_exception_when_reducing_with_null_quantity()` | `Inventory.reduceStock(...)` |
| 2.4 - Stock Availability Check | 🟢 Done | ✅ `should_check_stock_availability_correctly()`<br>✅ `should_throw_exception_when_checking_availability_with_null_quantity()` | `Inventory.isAvailable(...)` |
| **Category 3: Identity & Equality** | | | |
| 3.1 - Aggregate Equality | 🟢 Done | ✅ `should_verify_store_equality()`<br>✅ `should_verify_inventory_equality()` | `Store.equals()`, `Inventory.equals()` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Related Documentation
- [Inventory Application Layer](inventory-application.md) *(Upcoming)*
- [Inventory Infrastructure Layer](inventory-infrastructure.md) *(Upcoming)*
- [Inventory API Layer](inventory-api.md) *(Upcoming)*