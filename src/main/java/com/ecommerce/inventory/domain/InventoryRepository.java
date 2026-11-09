package com.ecommerce.inventory.domain;

import com.ecommerce.shared.domain.ProductId;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository {
    Inventory save(Inventory inventory);
    Optional<Inventory> findById(InventoryId id);
    Optional<Inventory> findByStoreIdAndProductId(StoreId storeId, ProductId productId);
    Optional<Inventory> findByStoreIdAndProductIdForUpdate(StoreId storeId, ProductId productId);
    List<Inventory> findByStoreId(StoreId storeId);
    List<Inventory> findByProductId(ProductId productId);
    boolean existsByStoreIdAndProductId(StoreId storeId, ProductId productId);
}
