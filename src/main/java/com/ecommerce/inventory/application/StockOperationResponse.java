package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;

public record StockOperationResponse(
        StoreId storeId,
        ProductId productId,
        Quantity quantity,
        int availableStock
) {
    public static StockOperationResponse of(
            StoreId storeId,
            ProductId productId,
            Quantity quantity,
            int availableStock
    ) {
        return new StockOperationResponse(storeId, productId, quantity, availableStock);
    }
}
