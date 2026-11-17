# Inventory Infrastructure Layer - Persistence & Mapping Specification

**Bounded Context:** Inventory  
**Layer:** Infrastructure Layer  
**Database Schema:** Oracle (`CO` Sample Schema)

---

## Overview

The Inventory Infrastructure Layer bridges the inventory domain model and the relational database. It fulfills the `StoreRepository` and `InventoryRepository` domain port interfaces using Spring Data JPA and Hibernate, mapping the `Store` and `Inventory` aggregate roots along with their value objects (`StoreId`, `InventoryId`, `StoreLogo`, `ProductId`) directly to the Oracle `STORES` and `INVENTORY` tables.

---

## Infrastructure Layer Responsibilities

- **Domain-to-Relational Mapping:**
  - Map the `Store` aggregate root to the `STORES` table via `StoreJpaEntity`.
  - Map the `Inventory` aggregate root to the `INVENTORY` table via `InventoryJpaEntity`.
- **Repository Adapter Implementations:**
  - `StoreRepositoryImpl` implementing `StoreRepository`, delegating to `SpringDataJpaStoreRepository`.
  - `InventoryRepositoryImpl` implementing `InventoryRepository`, delegating to `SpringDataJpaInventoryRepository`.
- **Identity & Value Object Conversion:**
  - Bidirectional conversions between domain value objects (`StoreId`, `InventoryId`, `ProductId`, `StoreLogo`) and JPA entity fields/primitives.
- **Concurrency & Pessimistic Locking:**
  - Execute pessimistic write locks (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) on `findByStoreIdAndProductIdForUpdate` to guarantee isolation and consistency during stock reduction and replenishment.
- **Graceful Null Handling:**
  - Handle null IDs or missing search parameters gracefully without throwing runtime null pointer exceptions.
- **Data Encapsulation:**
  - Maintain domain invariants and immutability while satisfying JPA/Hibernate persistence requirements.

---

## Oracle Database Schema Mapping

### Table: `STORES`

| Column Name | DB Type | Domain Representation | Nullable | Description |
| :--- | :--- | :--- | :--- | :--- |
| `STORE_ID` | `NUMBER` | `StoreId` (VO) | PK (Auto) | Unique store identifier |
| `STORE_NAME` | `VARCHAR2(255)` | `String` | NO (Unique) | Unique display name of the store |
| `WEB_ADDRESS` | `VARCHAR2(100)` | `String` | YES* | Store website URL (*at least one address required) |
| `PHYSICAL_ADDRESS` | `VARCHAR2(512)` | `String` | YES* | Physical location address (*at least one address required) |
| `LATITUDE` | `NUMBER(9,6)` | `BigDecimal` | YES | Geographic latitude coordinate (-90 to +90) |
| `LONGITUDE` | `NUMBER(9,6)` | `BigDecimal` | YES | Geographic longitude coordinate (-180 to +180) |
| `LOGO` | `BLOB` | `StoreLogo` (VO) | YES | Binary logo content |
| `LOGO_MIME_TYPE` | `VARCHAR2(512)` | Part of `StoreLogo` | YES | MIME type (e.g. `image/png`) |
| `LOGO_FILENAME` | `VARCHAR2(512)` | Part of `StoreLogo` | YES | Original logo filename |
| `LOGO_CHARSET` | `VARCHAR2(512)` | Part of `StoreLogo` | YES | Character set if applicable |
| `LOGO_LAST_UPDATED` | `DATE` | Part of `StoreLogo` | YES | Logo last modification timestamp |

*Constraint:* `STORE_AT_LEAST_ONE_ADDRESS_C` (`web_address IS NOT NULL OR physical_address IS NOT NULL`)

### Table: `INVENTORY`

| Column Name | DB Type | Domain Representation | Nullable | Description |
| :--- | :--- | :--- | :--- | :--- |
| `INVENTORY_ID` | `NUMBER` | `InventoryId` (VO) | PK (Auto) | Unique inventory record identifier |
| `STORE_ID` | `NUMBER` | `StoreId` (VO) | NO (FK) | Reference to `STORES` |
| `PRODUCT_ID` | `NUMBER` | `ProductId` (VO) | NO (FK) | Reference to `PRODUCTS` (Shared Kernel) |
| `PRODUCT_INVENTORY` | `NUMBER` | `int` | NO | Available stock quantity (non-negative) |

*Constraint:* `INVENTORY_STORE_PRODUCT_U` (Unique constraint on `STORE_ID` + `PRODUCT_ID`)

---

## Repository Operations (Use Cases)

### Category 1: Store Repository Operations

#### INFRA-STORE-1: Save Store Aggregate Root
- **Description:** Persist a newly created or updated `Store` aggregate, including optional logo content and address attributes.
- **Repository Method:** `Store save(Store store)`
- **Behavior:**
  - Inserts or updates record in `STORES`.
  - Reconstitutes and returns `Store` with assigned `StoreId`.

#### INFRA-STORE-2: Find Store by StoreId
- **Description:** Retrieve a single `Store` aggregate by its identifier.
- **Repository Method:** `Optional<Store> findById(StoreId id)`
- **Behavior:**
  - Queries `STORES` where `STORE_ID = :id`.
  - Returns `Optional.empty()` if `id` is null or if record is not found.
  - Reconstitutes domain aggregate if found.

#### INFRA-STORE-3: Find Store by Store Name
- **Description:** Retrieve a single `Store` aggregate by its unique store name.
- **Repository Method:** `Optional<Store> findByName(String storeName)`
- **Behavior:**
  - Queries `STORES` where `STORE_NAME = :storeName`.
  - Returns `Optional.empty()` if `storeName` is null or not found.
  - Reconstitutes domain aggregate if found.

#### INFRA-STORE-4: List All Stores
- **Description:** Retrieve all registered stores from the database.
- **Repository Method:** `List<Store> findAll()`
- **Behavior:**
  - Queries all records from `STORES`.
  - Reconstitutes and returns a list of domain aggregates.

#### INFRA-STORE-5: Check Store Existence by Store Name
- **Description:** Check if a store record exists with the specified store name.
- **Repository Method:** `boolean existsByName(String storeName)`
- **Behavior:**
  - Executes existence query against `STORES` where `STORE_NAME = :storeName`.
  - Returns `true` if exists, `false` otherwise. Returns `false` if `storeName` is null.

---

### Category 2: Inventory Repository Operations

#### INFRA-INV-1: Save Inventory Aggregate Root
- **Description:** Persist a newly created or modified `Inventory` aggregate.
- **Repository Method:** `Inventory save(Inventory inventory)`
- **Behavior:**
  - Inserts or updates record in `INVENTORY`.
  - Reconstitutes and returns `Inventory` with assigned `InventoryId`.

#### INFRA-INV-2: Find Inventory by InventoryId
- **Description:** Retrieve an inventory record by its primary key identifier.
- **Repository Method:** `Optional<Inventory> findById(InventoryId id)`
- **Behavior:**
  - Queries `INVENTORY` where `INVENTORY_ID = :id`.
  - Returns `Optional.empty()` if `id` is null or if record is not found.
  - Reconstitutes domain aggregate if found.

#### INFRA-INV-3: Find Inventory by StoreId and ProductId
- **Description:** Retrieve an inventory record for a specific store and product combination.
- **Repository Method:** `Optional<Inventory> findByStoreIdAndProductId(StoreId storeId, ProductId productId)`
- **Behavior:**
  - Queries `INVENTORY` where `STORE_ID = :storeId AND PRODUCT_ID = :productId`.
  - Returns `Optional.empty()` if either parameter is null or record does not exist.
  - Reconstitutes domain aggregate if found.

#### INFRA-INV-4: Find Inventory by StoreId and ProductId with Pessimistic Lock
- **Description:** Retrieve an inventory record with a database-level pessimistic write lock (`SELECT ... FOR UPDATE`).
- **Repository Method:** `Optional<Inventory> findByStoreIdAndProductIdForUpdate(StoreId storeId, ProductId productId)`
- **Behavior:**
  - Executes locked query against `INVENTORY` using `@Lock(LockModeType.PESSIMISTIC_WRITE)`.
  - Returns locked record reconstituted as domain aggregate.

#### INFRA-INV-5: List Inventory by StoreId
- **Description:** Retrieve all inventory records belonging to a specific store.
- **Repository Method:** `List<Inventory> findByStoreId(StoreId storeId)`
- **Behavior:**
  - Queries `INVENTORY` where `STORE_ID = :storeId`.
  - Reconstitutes and returns list of matching domain aggregates. Returns empty list if `storeId` is null.

#### INFRA-INV-6: List Inventory by ProductId
- **Description:** Retrieve all inventory records across all stores for a specific product.
- **Repository Method:** `List<Inventory> findByProductId(ProductId productId)`
- **Behavior:**
  - Queries `INVENTORY` where `PRODUCT_ID = :productId`.
  - Reconstitutes and returns list of matching domain aggregates. Returns empty list if `productId` is null.

#### INFRA-INV-7: Check Inventory Existence by StoreId and ProductId
- **Description:** Check if an inventory tracking record already exists for a store and product pair.
- **Repository Method:** `boolean existsByStoreIdAndProductId(StoreId storeId, ProductId productId)`
- **Behavior:**
  - Executes existence query against `INVENTORY` where `STORE_ID = :storeId AND PRODUCT_ID = :productId`.
  - Returns `true` if exists, `false` otherwise. Returns `false` if either parameter is null.

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Store Persistence** | | | |
| 1.1 - Save Store | 🟢 Done | ✅ `should_save_store_successfully()` | `StoreRepositoryImpl.save(...)` |
| 1.2 - Find Store by ID | 🟢 Done | ✅ `should_find_store_by_id()`<br>✅ `should_return_empty_when_store_id_is_null()` | `StoreRepositoryImpl.findById(...)` |
| 1.3 - Find Store by Name | 🟢 Done | ✅ `should_find_store_by_name()`<br>✅ `should_return_empty_when_store_name_is_null()` | `StoreRepositoryImpl.findByName(...)` |
| 1.4 - List All Stores | 🟢 Done | ✅ `should_list_all_stores()` | `StoreRepositoryImpl.findAll()` |
| 1.5 - Check Store Existence by Name | 🟢 Done | ✅ `should_check_store_exists_by_name()`<br>✅ `should_return_false_when_checking_existence_with_null_name()` | `StoreRepositoryImpl.existsByName(...)` |
| 1.6 - Store Logo Persistence | 🟢 Done | ✅ `should_persist_and_retrieve_store_with_logo()`<br>✅ `should_update_and_remove_store_logo()` | `StoreRepositoryImpl` / `StoreJpaEntity` |
| **Category 2: Inventory Stock Persistence** | | | |
| 2.1 - Save Inventory | 🟢 Done | ✅ `should_save_inventory_successfully()` | `InventoryRepositoryImpl.save(...)` |
| 2.2 - Find Inventory by ID | 🟢 Done | ✅ `should_find_inventory_by_id()`<br>✅ `should_return_empty_when_inventory_id_is_null()` | `InventoryRepositoryImpl.findById(...)` |
| 2.3 - Find Inventory by Store and Product | 🟢 Done | ✅ `should_find_inventory_by_store_id_and_product_id()`<br>✅ `should_return_empty_when_store_id_or_product_id_is_null()` | `InventoryRepositoryImpl.findByStoreIdAndProductId(...)` |
| 2.4 - Find Inventory with Pessimistic Lock | 🟢 Done | ✅ `should_find_inventory_by_store_and_product_for_update_with_pessimistic_lock()` | `InventoryRepositoryImpl.findByStoreIdAndProductIdForUpdate(...)` |
| 2.5 - List Inventory by Store | 🔴 TODO | ⬜ `should_find_inventory_by_store_id()`<br>⬜ `should_return_empty_list_when_store_id_is_null()` | `InventoryRepositoryImpl.findByStoreId(...)` |
| 2.6 - List Inventory by Product | 🔴 TODO | ⬜ `should_find_inventory_by_product_id()`<br>⬜ `should_return_empty_list_when_product_id_is_null()` | `InventoryRepositoryImpl.findByProductId(...)` |
| 2.7 - Check Inventory Existence | 🔴 TODO | ⬜ `should_check_inventory_exists_by_store_id_and_product_id()`<br>⬜ `should_return_false_when_checking_inventory_existence_with_null_ids()` | `InventoryRepositoryImpl.existsByStoreIdAndProductId(...)` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Test Strategy (Infrastructure Integration Tests)

- **Test Slice:** `@DataJpaTest` with `@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)` running against the configured Oracle instance (`FREEPDB1`).
- **Context Imports:**
  - `@Import(StoreRepositoryImpl.class)` for store persistence integration tests.
  - `@Import(InventoryRepositoryImpl.class)` for inventory stock persistence integration tests.
- **Transaction Rollback:** Automatic rollback on each test via `@Transactional`.
- **Scope:** Verify entity mappings, table constraints, identity generation, logo BLOB persistence, domain reconstitution, and pessimistic locking behavior.

---

## Related Documentation

- [Inventory Domain Business Rules](inventory-domain.md)
- [Inventory Application Layer](inventory-application.md)
- [Inventory API Layer](inventory-api.md) *(Upcoming)*