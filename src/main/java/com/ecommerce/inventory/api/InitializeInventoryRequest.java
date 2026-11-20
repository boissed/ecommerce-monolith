package com.ecommerce.inventory.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record InitializeInventoryRequest(
        @NotNull(message = "Store ID cannot be null")
        @Positive(message = "Store ID must be positive")
        Long storeId,

        @NotNull(message = "Product ID cannot be null")
        @Positive(message = "Product ID must be positive")
        Long productId,

        @Min(value = 0, message = "Initial stock cannot be negative")
        int initialStock
) {
}
