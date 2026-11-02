package com.ecommerce.inventory.domain;

public record StoreId(Long value) {

    public StoreId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("Store ID must be positive");
        }
    }
}