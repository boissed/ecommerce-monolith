package com.ecommerce.shared.domain;

public record Quantity(int value) {
    
    public Quantity {
        if (value <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
    }
}
