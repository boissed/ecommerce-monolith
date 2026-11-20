package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;

public record GetStoreLogoQuery(
        StoreId storeId
) {
}
