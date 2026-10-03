package com.ecommerce.product.domain.exception;

import com.ecommerce.shared.domain.ProductId;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(ProductId productId) {
        super("Product not found with ID: " + productId.value());
    }

    public ProductNotFoundException(String message) {
        super(message);
    }
}
