package com.ecommerce.inventory.api;

public record StockAvailabilityResponseDto(
        Long storeId,
        Long productId,
        int quantity,
        boolean available
) {
}
