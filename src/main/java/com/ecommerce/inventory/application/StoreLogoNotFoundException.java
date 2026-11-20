package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;

public class StoreLogoNotFoundException extends RuntimeException {
    public StoreLogoNotFoundException(StoreId id) {
        super(String.format("Store logo not found for store id: %d", id.value()));
    }
}
