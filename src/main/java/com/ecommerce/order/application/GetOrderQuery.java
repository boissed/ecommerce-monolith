package com.ecommerce.order.application;

import com.ecommerce.order.domain.OrderId;
import com.ecommerce.shared.domain.CustomerId;

public record GetOrderQuery(OrderId orderId, CustomerId requestingCustomerId) {
}
