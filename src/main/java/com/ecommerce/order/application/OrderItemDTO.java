package com.ecommerce.order.application;

import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;

public record OrderItemDTO(
        ProductId productId,
        String productName,
        Money price,
        Quantity quantity,
        Money subtotal
) {
}
