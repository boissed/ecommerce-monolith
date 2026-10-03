package com.ecommerce.order.application;

import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;

public record OrderItemCommand(ProductId productId, Quantity quantity) {
}
