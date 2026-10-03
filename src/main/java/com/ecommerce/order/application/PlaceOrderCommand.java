package com.ecommerce.order.application;

import com.ecommerce.shared.domain.CustomerId;

import java.util.List;

public record PlaceOrderCommand(CustomerId customerId, List<OrderItemCommand> items) {
}
