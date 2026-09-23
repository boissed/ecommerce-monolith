package com.ecommerce.order.domain.event;

import com.ecommerce.order.domain.OrderId;
import com.ecommerce.shared.domain.DomainEvent;

public class OrderConfirmedEvent extends DomainEvent {
    
    private final OrderId orderId;
    
    public OrderConfirmedEvent(OrderId orderId) {
        super();
        this.orderId = orderId;
    }
    
    public OrderId orderId() {
        return orderId;
    }
}
