# Inventory Application Layer - Services & Operations

**Bounded Context:** Inventory  
**Package:** `com.ecommerce.inventory.application`

---

## Overview

The Inventory Application Layer orchestrates domain logic for managing store locations and inventory stock levels across products. It coordinates interactions between repositories, domain aggregates (`Store`, `Inventory`), and domain event publishing while ensuring application-level constraints (e.g. unique store names, unique store-product mappings, and entity existence checks).

---

## Architecture & Responsibilities

- **Application Services:**
  - `StoreApplicationService` / `StoreApplicationServiceImpl` (Store lifecycle, logos, and queries)
  - `InventoryApplicationService` / `InventoryApplicationServiceImpl` (Stock initialization, replenishments, allocations, availability checks, and queries)
- **Commands & Queries:** Encapsulate input parameters (`CreateStoreCommand`, `UpdateStoreLogoCommand`, `GetStoreQuery`, `InitializeInventoryCommand`, `ReplenishStockCommand`, `ReduceStockCommand`, `CheckStockAvailabilityQuery`, `GetInventoryQuery`).
- **Response DTOs:** Projections returned to callers (`StoreResponse`, `InventoryResponse`, `StockOperationResponse`).
- **Domain Event Publication:** Emits `StockReplenishedEvent` and `StockReducedEvent` after successful state modifications.
- **Application Exceptions:** Provides contextual application-level exceptions (`StoreNotFoundException`, `StoreAlreadyExistsException`, `InventoryNotFoundException`, `InventoryAlreadyExistsException`).

---

## Use Cases Specification

### Category 1: Store Management

#### 1.1: Create Store
**As an** operations administrator  
**I want to** create a new store location  
**So that** inventory and fulfillment centers can be established

**Command:** `CreateStoreCommand(String storeName, String webAddress, String physicalAddress, BigDecimal latitude, BigDecimal longitude)`  
**Result:** `StoreId`

- ✅ Creates and persists a new `Store` aggregate via `StoreRepository`
- ❌ Throws `StoreAlreadyExistsException` if a store with the same name already exists

---

#### 1.2: Update Store Logo
**As an** operations administrator  
**I want to** upload or update a store's logo  
**So that** store branding is kept up to date

**Command:** `UpdateStoreLogoCommand(StoreId storeId, byte[] content, String mimeType, String filename, String charset)`  
**Result:** `void`

- ✅ Updates store logo and saves via `StoreRepository`
- ❌ Throws `StoreNotFoundException` if the store does not exist

---

#### 1.3: Remove Store Logo
**As an** operations administrator  
**I want to** remove a store's logo  
**So that** outdated branding can be cleared

**Command:** `RemoveStoreLogoCommand(StoreId storeId)`  
**Result:** `void`

- ✅ Clears store logo and saves via `StoreRepository`
- ❌ Throws `StoreNotFoundException` if the store does not exist

---

#### 1.4: Get Store
**As a** system user or client service  
**I want to** retrieve store details by ID, name, or retrieve all stores  
**So that** store information can be displayed and referenced

**Query:** `GetStoreQuery(StoreId storeId)` / `getStoreByName(String name)` / `getAllStores()`  
**Result:** `StoreResponse` or `List<StoreResponse>`

- ✅ Retrieves store details by `StoreId`
- ✅ Retrieves store details by name
- ✅ Lists all registered stores
- ❌ Throws `StoreNotFoundException` when querying a non-existent store by ID or name

---

### Category 2: Inventory Stock Management

#### 2.1: Initialize Inventory
**As an** inventory manager  
**I want to** initialize stock tracking for a product at a specific store  
**So that** product availability can be tracked at that location

**Command:** `InitializeInventoryCommand(StoreId storeId, ProductId productId, int initialStock)`  
**Result:** `InventoryId`

- ✅ Validates that the store exists in `StoreRepository`
- ✅ Checks that no inventory record already exists for the given `(storeId, productId)` pair
- ✅ Creates and persists a new `Inventory` aggregate
- ❌ Throws `StoreNotFoundException` if the store does not exist
- ❌ Throws `InventoryAlreadyExistsException` if inventory for this store and product is already initialized

---

#### 2.2: Replenish Stock
**As an** inventory manager  
**I want to** increase the stock level for a product at a store  
**So that** newly received stock is available for ordering

**Command:** `ReplenishStockCommand(StoreId storeId, ProductId productId, Quantity quantity)`  
**Result:** `StockOperationResponse`

- ✅ Loads inventory record for `(storeId, productId)`
- ✅ Calls `inventory.replenishStock(quantity)`
- ✅ Persists updated inventory via `InventoryRepository`
- ✅ Publishes `StockReplenishedEvent`
- ✅ Returns `StockOperationResponse` containing `storeId`, `productId`, `quantity`, and updated `availableStock`
- ❌ Throws `InventoryNotFoundException` if no inventory record exists

---

#### 2.3: Reduce Stock
**As an** order fulfillment service  
**I want to** reduce stock for a product at a store upon purchase  
**So that** inventory is accurately decremented and overselling is prevented

**Command:** `ReduceStockCommand(StoreId storeId, ProductId productId, Quantity quantity)`  
**Result:** `StockOperationResponse`

- ✅ Loads inventory record for `(storeId, productId)`
- ✅ Calls `inventory.reduceStock(quantity)`
- ✅ Persists updated inventory via `InventoryRepository`
- ✅ Publishes `StockReducedEvent`
- ✅ Returns `StockOperationResponse` containing `storeId`, `productId`, `quantity`, and updated `availableStock`
- ❌ Throws `InventoryNotFoundException` if no inventory record exists
- ❌ Throws `InsufficientStockException` if requested quantity exceeds current stock

---

#### 2.4: Check Stock Availability
**As an** ordering or checkout service  
**I want to** verify whether a store has sufficient stock for a product  
**So that** cart and checkout validation can proceed

**Query:** `CheckStockAvailabilityQuery(StoreId storeId, ProductId productId, Quantity quantity)`  
**Result:** `boolean`

- ✅ Returns `true` if inventory exists and available stock >= requested quantity
- ✅ Returns `false` if inventory exists and available stock < requested quantity
- ❌ Throws `InventoryNotFoundException` if no inventory record exists

---

#### 2.5: Get Inventory
**As a** client or catalog service  
**I want to** query inventory records by store and product, by store, or by product  
**So that** stock counts can be inspected across channels

**Query:** `GetInventoryQuery` / `getInventoryByStore(StoreId storeId)` / `getInventoryByProduct(ProductId productId)`  
**Result:** `InventoryResponse` or `List<InventoryResponse>`

- ✅ Retrieves inventory record for a specific store and product
- ✅ Lists all inventory records for a given store
- ✅ Lists all inventory records for a given product
- ❌ Throws `InventoryNotFoundException` if querying a specific `(storeId, productId)` that does not exist

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Store Management** | | | |
| 1.1 - Create Store |  Done | ✅ `should_create_store_successfully()`<br>✅ `should_throw_exception_when_store_name_already_exists()` | `StoreApplicationService.createStore(...)` |
| 1.2 - Update Store Logo |  Done | ✅ `should_update_store_logo_successfully()`<br>✅ `should_throw_exception_when_updating_logo_for_non_existent_store()` | `StoreApplicationService.updateStoreLogo(...)` |
| 1.3 - Remove Store Logo |  Done | ✅ `should_remove_store_logo_successfully()`<br>✅ `should_throw_exception_when_removing_logo_for_non_existent_store()` | `StoreApplicationService.removeStoreLogo(...)` |
| 1.4 - Get Store |  Done | ✅ `should_get_store_by_id_successfully()`<br>✅ `should_throw_exception_when_store_not_found_by_id()`<br>✅ `should_get_store_by_name_successfully()`<br>✅ `should_throw_exception_when_store_not_found_by_name()`<br>✅ `should_list_all_stores()` | `StoreApplicationService.getStore(...)` |
| **Category 2: Inventory Stock Management** | | | |
| 2.1 - Initialize Inventory |  Done | ✅ `should_initialize_inventory_successfully()`<br>✅ `should_throw_exception_when_initializing_inventory_for_non_existent_store()`<br>✅ `should_throw_exception_when_inventory_already_exists()` | `InventoryApplicationService.initializeInventory(...)` |
| 2.2 - Replenish Stock |  Done | ✅ `should_replenish_stock_successfully()`<br>✅ `should_publish_stock_replenished_event_when_stock_replenished()`<br>✅ `should_throw_exception_when_replenishing_non_existent_inventory()` | `InventoryApplicationService.replenishStock(...)` |
| 2.3 - Reduce Stock |  Done | ✅ `should_reduce_stock_successfully()`<br>✅ `should_publish_stock_reduced_event_when_stock_reduced()`<br>✅ `should_throw_exception_when_reducing_non_existent_inventory()`<br>✅ `should_throw_exception_when_stock_is_insufficient()` | `InventoryApplicationService.reduceStock(...)` |
| 2.4 - Check Stock Availability |  Done | ✅ `should_return_true_when_stock_is_available()`<br>✅ `should_return_false_when_stock_is_not_available()`<br>✅ `should_throw_exception_when_checking_availability_for_non_existent_inventory()` | `InventoryApplicationService.isStockAvailable(...)` |
| 2.5 - Get Inventory |  Done | ✅ `should_get_inventory_by_store_and_product()`<br>✅ `should_throw_exception_when_inventory_not_found_by_store_and_product()`<br>✅ `should_list_inventory_by_store()`<br>✅ `should_list_inventory_by_product()` | `InventoryApplicationService.getInventory(...)` |

*Legend:  TODO |  In Progress |  Done*

---

## Related Documentation
- [Inventory Domain Layer](inventory-domain.md)
- [Inventory Infrastructure Layer](inventory-infrastructure.md)
- [Inventory API Layer](inventory-api.md)