package com.ecommerce.shared.domain;

public record CustomerId(Long value) {
    
    public CustomerId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("Customer ID must be positive");
        }
    }
}
