package com.ecommerce.inventory.infrastructure.messaging;

import com.ecommerce.inventory.domain.event.StockReducedEvent;
import com.ecommerce.inventory.domain.event.StockReplenishedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class InventoryAuditEventListener {

    @EventListener
    public void handleStockReduced(StockReducedEvent event) {
        log.info("Stock reduced audit: storeId={}, productId={}, quantity={}, newStockLevel={}, occurredAt={}",
                event.storeId().value(),
                event.productId().value(),
                event.quantity().value(),
                event.newStockLevel(),
                event.occurredAt());
    }

    @EventListener
    public void handleStockReplenished(StockReplenishedEvent event) {
        log.info("Stock replenished audit: storeId={}, productId={}, quantity={}, newStockLevel={}, occurredAt={}",
                event.storeId().value(),
                event.productId().value(),
                event.quantity().value(),
                event.newStockLevel(),
                event.occurredAt());
    }
}
