package com.ecommerce.order.domain.event;

import com.ecommerce.order.domain.OrderId;
import com.ecommerce.shared.domain.DomainEvent;

public class OrderCancelledEvent extends DomainEvent {
    
    private final OrderId orderId;
    
    public OrderCancelledEvent(OrderId orderId) {
        super();
        this.orderId = orderId;
    }
    
    public OrderId orderId() {
        return orderId;
    }
}
