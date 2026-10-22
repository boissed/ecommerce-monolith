package com.ecommerce.product.api;

import com.ecommerce.product.application.ProductResponse;

import java.math.BigDecimal;

public record ProductDetailsResponse(
        Long id,
        String name,
        BigDecimal unitPrice,
        String detailsJson,
        boolean hasImage,
        String imageFilename,
        String imageMimeType
) {
    public static ProductDetailsResponse from(ProductResponse response) {
        return new ProductDetailsResponse(
                response.id().value(),
                response.name(),
                response.unitPrice().amount(),
                response.detailsJson(),
                response.hasImage(),
                response.imageFilename(),
                response.imageMimeType()
        );
    }
}
