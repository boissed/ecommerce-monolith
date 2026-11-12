package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreId;

public record UpdateStoreLogoCommand(
        StoreId storeId,
        byte[] content,
        String mimeType,
        String filename,
        String charset
) {
}
