package com.ecommerce.inventory.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReplenishStockRequest(
        @NotNull(message = "Store ID cannot be null")
        @Positive(message = "Store ID must be positive")
        Long storeId,

        @NotNull(message = "Product ID cannot be null")
        @Positive(message = "Product ID must be positive")
        Long productId,

        @NotNull(message = "Quantity cannot be null")
        @Positive(message = "Quantity must be positive")
        Integer quantity
) {
}
