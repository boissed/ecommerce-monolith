package com.ecommerce.shared.domain;

import java.time.Instant;

public abstract class DomainEvent {
    
    private final Instant occurredOn;
    
    protected DomainEvent() {
        this.occurredOn = Instant.now();
    }
    
    public Instant occurredOn() {
        return occurredOn;
    }
}
