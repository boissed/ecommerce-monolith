package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreId;
import java.math.BigDecimal;

public record StoreResponse(
        StoreId id,
        String storeName,
        String webAddress,
        String physicalAddress,
        BigDecimal latitude,
        BigDecimal longitude,
        boolean hasLogo,
        String logoFilename,
        String logoMimeType
) {
    public static StoreResponse from(Store store) {
        boolean hasLogo = store.logo() != null;
        return new StoreResponse(
                store.id(),
                store.storeName(),
                store.webAddress(),
                store.physicalAddress(),
                store.latitude(),
                store.longitude(),
                hasLogo,
                hasLogo ? store.logo().filename() : null,
                hasLogo ? store.logo().mimeType() : null
        );
    }
}
