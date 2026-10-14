package com.ecommerce.order.api;

import java.math.BigDecimal;

public record OrderSummaryResponse(
        String orderId,
        String status,
        BigDecimal totalAmount,
        int itemCount
) {}
