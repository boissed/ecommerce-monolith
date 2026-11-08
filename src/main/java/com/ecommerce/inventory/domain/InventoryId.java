package com.ecommerce.inventory.domain;

public record InventoryId(Long value) {

    public InventoryId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("Inventory ID must be positive");
        }
    }
}
