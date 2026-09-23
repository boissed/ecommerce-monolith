package com.ecommerce.order.domain;

import java.util.Objects;
import java.util.UUID;

public record OrderId(String value) {
    
    public OrderId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }
    }
    
    public static OrderId generate() {
        return new OrderId(UUID.randomUUID().toString());
    }
}
