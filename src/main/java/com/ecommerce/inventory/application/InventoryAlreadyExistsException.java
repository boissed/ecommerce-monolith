package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.ProductId;

public class InventoryAlreadyExistsException extends RuntimeException {
    public InventoryAlreadyExistsException(StoreId storeId, ProductId productId) {
        super(String.format("Inventory already exists for store %d and product %d", storeId.value(), productId.value()));
    }
    public InventoryAlreadyExistsException(String message) {
        super(message);
    }
}