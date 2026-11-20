
package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.InventoryResponse;

public record InventoryResponseDto(
        Long id,
        Long storeId,
        Long productId,
        int productInventory
) {
    public static InventoryResponseDto from(InventoryResponse response) {
        return new InventoryResponseDto(
                response.id().value(),
                response.storeId().value(),
                response.productId().value(),
                response.productInventory()
        );
    }
}
