package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;

public class StoreNotFoundException extends RuntimeException {
    public StoreNotFoundException(StoreId id) {
        super(String.format("Store not found with id: %d", id.value()));
    }
    public StoreNotFoundException(String message) {
        super(message);
    }
}
