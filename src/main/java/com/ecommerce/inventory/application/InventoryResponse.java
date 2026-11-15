package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.ProductId;

public record InventoryResponse(
        InventoryId id,
        StoreId storeId,
        ProductId productId,
        int productInventory
) {
    public static InventoryResponse from(Inventory inventory) {
        return new InventoryResponse(
                inventory.id(),
                inventory.storeId(),
                inventory.productId(),
                inventory.productInventory()
        );
    }
}