package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.ProductId;

public record GetInventoryQuery(
        StoreId storeId,
        ProductId productId
) {
}
