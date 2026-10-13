package com.ecommerce.order.api;

import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(
        String orderId,
        Long customerId,
        String status,
        BigDecimal totalAmount,
        List<OrderItemResponse> items
) {}
