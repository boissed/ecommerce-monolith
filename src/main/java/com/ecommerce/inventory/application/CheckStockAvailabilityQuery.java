package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;

public record CheckStockAvailabilityQuery(
        StoreId storeId,
        ProductId productId,
        Quantity quantity
) {
}
