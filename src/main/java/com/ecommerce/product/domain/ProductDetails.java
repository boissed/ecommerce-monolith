package com.ecommerce.product.domain;

import com.ecommerce.product.domain.exception.ProductValidationException;

public record ProductDetails(String value) {

    public ProductDetails {
        if (value == null || value.isBlank()) {
            throw new ProductValidationException("Product details JSON cannot be blank");
        }
        String trimmed = value.trim();
        if (!((trimmed.startsWith("{") && trimmed.endsWith("}"))
                || (trimmed.startsWith("[") && trimmed.endsWith("]")))) {
            throw new ProductValidationException("Product details must be valid JSON");
        }
    }

    public static ProductDetails of(String json) {
        return new ProductDetails(json);
    }
}