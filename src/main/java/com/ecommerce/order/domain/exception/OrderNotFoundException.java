package com.ecommerce.order.domain.exception;

import com.ecommerce.order.domain.OrderId;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(OrderId orderId) {
        super("Order not found with ID: " + orderId.value());
    }

    public OrderNotFoundException(String message) {
        super(message);
    }
}
