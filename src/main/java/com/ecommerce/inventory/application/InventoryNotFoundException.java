package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.ProductId;

public class InventoryNotFoundException extends RuntimeException {
    public InventoryNotFoundException(StoreId storeId, ProductId productId) {
        super(String.format("Inventory not found for store %d and product %d", storeId.value(), productId.value()));
    }
    public InventoryNotFoundException(String message) {
        super(message);
    }
}
