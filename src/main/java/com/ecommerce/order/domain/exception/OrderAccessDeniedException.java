package com.ecommerce.order.domain.exception;

import com.ecommerce.order.domain.OrderId;
import com.ecommerce.shared.domain.CustomerId;

public class OrderAccessDeniedException extends RuntimeException {

    public OrderAccessDeniedException(CustomerId customerId, OrderId orderId) {
        super(String.format("Customer %s does not have permission to modify order %s",
                customerId.value(), orderId.value()));
    }

    public OrderAccessDeniedException(String message) {
        super(message);
    }
}
