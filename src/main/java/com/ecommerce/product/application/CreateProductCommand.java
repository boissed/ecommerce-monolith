package com.ecommerce.product.application;

import com.ecommerce.shared.domain.Money;

public record CreateProductCommand(
        String name,
        Money unitPrice,
        String detailsJson
) {
}
