package com.ecommerce.shipping.infrastructure.messaging;

import com.ecommerce.shipping.domain.event.ShipmentCreatedEvent;
import com.ecommerce.shipping.domain.event.ShipmentDeliveredEvent;
import com.ecommerce.shipping.domain.event.ShipmentInTransitEvent;
import com.ecommerce.shipping.domain.event.ShipmentShippedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ShippingNotificationEventListener {

    @EventListener
    public void handleShipmentCreated(ShipmentCreatedEvent event) {
        log.info("Shipment created notification: shipmentId={}, storeId={}, customerId={}, deliveryAddress={}, occurredAt={}",
                event.shipmentId().value(),
                event.storeId().value(),
                event.customerId().value(),
                event.deliveryAddress(),
                event.occurredAt());
    }

    @EventListener
    public void handleShipmentShipped(ShipmentShippedEvent event) {
        log.info("Shipment shipped notification: shipmentId={}, occurredAt={}",
                event.shipmentId().value(),
                event.occurredAt());
    }

    @EventListener
    public void handleShipmentInTransit(ShipmentInTransitEvent event) {
        log.info("Shipment in transit notification: shipmentId={}, occurredAt={}",
                event.shipmentId().value(),
                event.occurredAt());
    }

    @EventListener
    public void handleShipmentDelivered(ShipmentDeliveredEvent event) {
        log.info("Shipment delivered notification: shipmentId={}, occurredAt={}",
                event.shipmentId().value(),
                event.occurredAt());
    }
}