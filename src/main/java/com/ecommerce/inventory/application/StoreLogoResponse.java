package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.StoreLogo;

public record StoreLogoResponse(
        byte[] content,
        String mimeType,
        String filename
) {
    public static StoreLogoResponse from(StoreLogo logo) {
        return new StoreLogoResponse(
                logo.content(),
                logo.mimeType(),
                logo.filename()
        );
    }
}
