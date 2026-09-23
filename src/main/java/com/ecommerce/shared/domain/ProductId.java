package com.ecommerce.shared.domain;

public record ProductId(Long value) {
    
    public ProductId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("Product ID must be positive");
        }
    }
}
