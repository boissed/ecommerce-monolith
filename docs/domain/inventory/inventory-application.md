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

| Use Case | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Store Management** | | | |
| APP-1.1 - Create Store | 🟢 Done | ✅ `should_create_store_successfully()` | `StoreApplicationService.createStore(...)` |
| APP-1.2 - Reject Duplicate Store Name | 🟢 Done | ✅ `should_throw_exception_when_store_name_already_exists()` | `StoreApplicationService.createStore(...)` |
| APP-1.3 - Update Store Logo | 🟢 Done | ✅ `should_update_store_logo_successfully()` | `StoreApplicationService.updateStoreLogo(...)` |
| APP-1.4 - Reject Logo Update for Missing Store | 🟢 Done | ✅ `should_throw_exception_when_updating_logo_for_non_existent_store()` | `StoreApplicationService.updateStoreLogo(...)` |
| APP-1.5 - Remove Store Logo | 🟢 Done | ✅ `should_remove_store_logo_successfully()` | `StoreApplicationService.removeStoreLogo(...)` |
| APP-1.6 - Reject Logo Removal for Missing Store | 🟢 Done | ✅ `should_throw_exception_when_removing_logo_for_non_existent_store()` | `StoreApplicationService.removeStoreLogo(...)` |
| APP-1.7 - Get Store by ID | 🟢 Done | ✅ `should_get_store_by_id_successfully()` | `StoreApplicationService.getStore(...)` |
| APP-1.8 - Reject Missing Store by ID | 🟢 Done | ✅ `should_throw_exception_when_store_not_found_by_id()` | `StoreApplicationService.getStore(...)` |
| APP-1.9 - Get Store by Name | 🟢 Done | ✅ `should_get_store_by_name_successfully()` | `StoreApplicationService.getStoreByName(...)` |
| APP-1.10 - Reject Missing Store by Name | 🟢 Done | ✅ `should_throw_exception_when_store_not_found_by_name()` | `StoreApplicationService.getStoreByName(...)` |
| APP-1.11 - List All Stores | 🟢 Done | ✅ `should_list_all_stores()` | `StoreApplicationService.getAllStores()` |
| **Category 2: Inventory Stock Management** | | | |
| APP-2.1 - Initialize Inventory | 🟢 Done | ✅ `should_initialize_inventory_successfully()` | `InventoryApplicationService.initializeInventory(...)` |
| APP-2.2 - Reject Initialization for Missing Store | 🟢 Done | ✅ `should_throw_exception_when_initializing_inventory_for_non_existent_store()` | `InventoryApplicationService.initializeInventory(...)` |
| APP-2.3 - Reject Duplicate Store-Product Inventory | 🟢 Done | ✅ `should_throw_exception_when_inventory_already_exists()` | `InventoryApplicationService.initializeInventory(...)` |
| APP-2.4 - Replenish Stock | 🟢 Done | ✅ `should_replenish_stock_successfully()` | `InventoryApplicationService.replenishStock(...)` |
| APP-2.5 - Publish Event on Stock Replenishment | 🟢 Done | ✅ `should_publish_stock_replenished_event_when_stock_replenished()` | `InventoryApplicationService.replenishStock(...)` |
| APP-2.6 - Reject Replenishing Missing Inventory | 🟢 Done | ✅ `should_throw_exception_when_replenishing_non_existent_inventory()` | `InventoryApplicationService.replenishStock(...)` |
| APP-2.7 - Reduce Stock | 🟢 Done | ✅ `should_reduce_stock_successfully()` | `InventoryApplicationService.reduceStock(...)` |
| APP-2.8 - Publish Event on Stock Reduction | 🟢 Done | ✅ `should_publish_stock_reduced_event_when_stock_reduced()` | `InventoryApplicationService.reduceStock(...)` |
| APP-2.9 - Reject Reducing Missing Inventory | 🟢 Done | ✅ `should_throw_exception_when_reducing_non_existent_inventory()` | `InventoryApplicationService.reduceStock(...)` |
| APP-2.10 - Reject Stock Reduction Exceeding Available Level | 🟢 Done | ✅ `should_throw_exception_when_stock_is_insufficient()` | `InventoryApplicationService.reduceStock(...)` |
| APP-2.11 - Check Stock Availability (In Stock) | 🟢 Done | ✅ `should_return_true_when_stock_is_available()` | `InventoryApplicationService.isStockAvailable(...)` |
| APP-2.12 - Check Stock Availability (Out of Stock / Insufficient) | 🟢 Done | ✅ `should_return_false_when_stock_is_not_available()` | `InventoryApplicationService.isStockAvailable(...)` |
| APP-2.13 - Reject Checking Availability for Missing Inventory | 🟢 Done | ✅ `should_throw_exception_when_checking_availability_for_non_existent_inventory()` | `InventoryApplicationService.isStockAvailable(...)` |
| APP-2.14 - Get Inventory by Store and Product | 🟢 Done | ✅ `should_get_inventory_by_store_and_product()` | `InventoryApplicationService.getInventory(...)` |
| APP-2.15 - Reject Missing Inventory by Store and Product | 🟢 Done | ✅ `should_throw_exception_when_inventory_not_found_by_store_and_product()` | `InventoryApplicationService.getInventory(...)` |
| APP-2.16 - List Inventory by Store | 🟢 Done | ✅ `should_list_inventory_by_store()` | `InventoryApplicationService.getInventoryByStore(...)` |
| APP-2.17 - List Inventory by Product | 🟢 Done | ✅ `should_list_inventory_by_product()` | `InventoryApplicationService.getInventoryByProduct(...)` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Related Documentation
- [Inventory Domain Layer](inventory-domain.md)
- [Inventory Infrastructure Layer](inventory-infrastructure.md)
- [Inventory API Layer](inventory-api.md)