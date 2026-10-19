package com.ecommerce.product.application;

import com.ecommerce.shared.domain.ProductId;

public record UpdateProductDetailsCommand(
        ProductId productId,
        String detailsJson
) {
}
