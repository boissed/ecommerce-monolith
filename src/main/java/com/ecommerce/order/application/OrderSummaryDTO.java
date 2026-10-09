package com.ecommerce.order.application;

import com.ecommerce.order.domain.OrderId;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.shared.domain.Money;

public record OrderSummaryDTO(
        OrderId orderId,
        OrderStatus status,
        Money totalAmount,
        int itemCount
) {
}
