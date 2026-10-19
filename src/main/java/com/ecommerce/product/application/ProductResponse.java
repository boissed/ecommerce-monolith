package com.ecommerce.product.application;

import com.ecommerce.product.domain.Product;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;

public record ProductResponse(
        ProductId id,
        String name,
        Money unitPrice,
        String detailsJson,
        boolean hasImage,
        String imageFilename,
        String imageMimeType
) {
    public static ProductResponse from(Product product) {
        String detailsJson = product.details() != null ? product.details().value() : null;
        boolean hasImage = product.image() != null;
        String imageFilename = hasImage ? product.image().filename() : null;
        String imageMimeType = hasImage ? product.image().mimeType() : null;

        return new ProductResponse(
                product.id(),
                product.name(),
                product.unitPrice(),
                detailsJson,
                hasImage,
                imageFilename,
                imageMimeType
        );
    }
}
