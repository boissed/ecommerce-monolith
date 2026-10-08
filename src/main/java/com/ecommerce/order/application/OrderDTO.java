package com.ecommerce.order.application;

import com.ecommerce.order.domain.OrderId;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.Money;

import java.util.List;

public record OrderDTO(
        OrderId orderId,
        CustomerId customerId,
        OrderStatus status,
        Money totalAmount,
        List<OrderItemDTO> items
) {
}
