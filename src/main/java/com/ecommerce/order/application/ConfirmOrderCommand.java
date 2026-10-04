package com.ecommerce.order.application;

import com.ecommerce.order.domain.OrderId;

public record ConfirmOrderCommand(OrderId orderId) {
}
