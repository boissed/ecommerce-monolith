package com.ecommerce.product.application;

import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;

public record ChangeProductPriceCommand(
        ProductId productId,
        Money newPrice
) {
}
