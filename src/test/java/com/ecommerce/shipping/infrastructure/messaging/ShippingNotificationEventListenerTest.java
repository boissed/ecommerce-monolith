package com.ecommerce.shipping.infrastructure.messaging;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.domain.ShipmentId;
import com.ecommerce.shipping.domain.event.ShipmentCreatedEvent;
import com.ecommerce.shipping.domain.event.ShipmentDeliveredEvent;
import com.ecommerce.shipping.domain.event.ShipmentInTransitEvent;
import com.ecommerce.shipping.domain.event.ShipmentShippedEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ShippingNotificationEventListener Unit Tests")
class ShippingNotificationEventListenerTest {

    private ShippingNotificationEventListener listener;
    private ListAppender<ILoggingEvent> logAppender;
    private Logger logger;

    @BeforeEach
    void setUp() {
        listener = new ShippingNotificationEventListener();
        logger = (Logger) LoggerFactory.getLogger(ShippingNotificationEventListener.class);
        logAppender = new ListAppender<>();
        logAppender.start();
        logger.addAppender(logAppender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(logAppender);
    }

    @Test
    @DisplayName("3.2 - Should log tracking notification when ShipmentCreatedEvent is handled")
    void should_handle_shipment_created_event() {
        // Given
        ShipmentId shipmentId = new ShipmentId(100L);
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(10L);
        String deliveryAddress = "123 Main Street";
        Instant occurredAt = Instant.now();
        ShipmentCreatedEvent event = new ShipmentCreatedEvent(shipmentId, storeId, customerId, deliveryAddress, occurredAt);

        // When
        listener.handleShipmentCreated(event);

        // Then
        assertThat(logAppender.list)
                .extracting(ILoggingEvent::getFormattedMessage)
                .anySatisfy(message -> {
                    assertThat(message).contains("Shipment created notification");
                    assertThat(message).contains("shipmentId=100");
                    assertThat(message).contains("storeId=1");
                    assertThat(message).contains("customerId=10");
                });
    }

    @Test
    @DisplayName("3.2 - Should log tracking notification when ShipmentShippedEvent is handled")
    void should_handle_shipment_shipped_event() {
        // Given
        ShipmentId shipmentId = new ShipmentId(101L);
        Instant occurredAt = Instant.now();
        ShipmentShippedEvent event = new ShipmentShippedEvent(shipmentId, occurredAt);

        // When
        listener.handleShipmentShipped(event);

        // Then
        assertThat(logAppender.list)
                .extracting(ILoggingEvent::getFormattedMessage)
                .anySatisfy(message -> {
                    assertThat(message).contains("Shipment shipped notification");
                    assertThat(message).contains("shipmentId=101");
                });
    }

    @Test
    @DisplayName("3.2 - Should log tracking notification when ShipmentInTransitEvent is handled")
    void should_handle_shipment_in_transit_event() {
        // Given
        ShipmentId shipmentId = new ShipmentId(102L);
        Instant occurredAt = Instant.now();
        ShipmentInTransitEvent event = new ShipmentInTransitEvent(shipmentId, occurredAt);

        // When
        listener.handleShipmentInTransit(event);

        // Then
        assertThat(logAppender.list)
                .extracting(ILoggingEvent::getFormattedMessage)
                .anySatisfy(message -> {
                    assertThat(message).contains("Shipment in transit notification");
                    assertThat(message).contains("shipmentId=102");
                });
    }

    @Test
    @DisplayName("3.2 - Should log tracking notification when ShipmentDeliveredEvent is handled")
    void should_handle_shipment_delivered_event() {
        // Given
        ShipmentId shipmentId = new ShipmentId(103L);
        Instant occurredAt = Instant.now();
        ShipmentDeliveredEvent event = new ShipmentDeliveredEvent(shipmentId, occurredAt);

        // When
        listener.handleShipmentDelivered(event);

        // Then
        assertThat(logAppender.list)
                .extracting(ILoggingEvent::getFormattedMessage)
                .anySatisfy(message -> {
                    assertThat(message).contains("Shipment delivered notification");
                    assertThat(message).contains("shipmentId=103");
                });
    }
}