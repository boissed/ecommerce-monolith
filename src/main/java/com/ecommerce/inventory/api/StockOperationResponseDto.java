package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.StockOperationResponse;

public record StockOperationResponseDto(
        Long storeId,
        Long productId,
        int quantity,
        int availableStock
) {
    public static StockOperationResponseDto from(StockOperationResponse response) {
        return new StockOperationResponseDto(
                response.storeId().value(),
                response.productId().value(),
                response.quantity().value(),
                response.availableStock()
        );
    }
}
