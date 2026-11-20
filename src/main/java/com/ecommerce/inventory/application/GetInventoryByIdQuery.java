package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.InventoryId;

public record GetInventoryByIdQuery(
        InventoryId inventoryId
) {
}
