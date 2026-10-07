package com.ecommerce.order.application;

import com.ecommerce.order.domain.OrderId;
import com.ecommerce.shared.domain.CustomerId;

public record CancelOrderCommand(OrderId orderId, CustomerId requestingCustomerId, String reason) {
}
