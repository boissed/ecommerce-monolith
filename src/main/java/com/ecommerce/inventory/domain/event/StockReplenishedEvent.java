package com.ecommerce.inventory.domain.event;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import java.time.Instant;

public record StockReplenishedEvent(
        StoreId storeId,
        ProductId productId,
        Quantity quantity,
        int newStockLevel,
        Instant occurredAt
) {
    public StockReplenishedEvent(StoreId storeId, ProductId productId, Quantity quantity, int newStockLevel) {
        this(storeId, productId, quantity, newStockLevel, Instant.now());
    }
}
