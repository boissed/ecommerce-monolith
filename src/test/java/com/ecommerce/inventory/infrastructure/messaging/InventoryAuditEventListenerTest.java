package com.ecommerce.inventory.infrastructure.messaging;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.event.StockReducedEvent;
import com.ecommerce.inventory.domain.event.StockReplenishedEvent;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("InventoryAuditEventListener Unit Tests")
class InventoryAuditEventListenerTest {

    private InventoryAuditEventListener listener;
    private ListAppender<ILoggingEvent> logAppender;
    private Logger logger;

    @BeforeEach
    void setUp() {
        listener = new InventoryAuditEventListener();
        logger = (Logger) LoggerFactory.getLogger(InventoryAuditEventListener.class);
        logAppender = new ListAppender<>();
        logAppender.start();
        logger.addAppender(logAppender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(logAppender);
    }

    @Test
    @DisplayName("3.1 - Should log audit information when StockReducedEvent is handled")
    void should_handle_stock_reduced_event() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(101L);
        Quantity quantity = new Quantity(5);
        int newStockLevel = 45;
        StockReducedEvent event = new StockReducedEvent(storeId, productId, quantity, newStockLevel, Instant.now());

        // When
        listener.handleStockReduced(event);

        // Then
        assertThat(logAppender.list)
                .extracting(ILoggingEvent::getFormattedMessage)
                .anySatisfy(message -> {
                    assertThat(message).contains("Stock reduced audit");
                    assertThat(message).contains("storeId=1");
                    assertThat(message).contains("productId=101");
                    assertThat(message).contains("quantity=5");
                    assertThat(message).contains("newStockLevel=45");
                });
    }

    @Test
    @DisplayName("3.1 - Should log audit information when StockReplenishedEvent is handled")
    void should_handle_stock_replenished_event() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(101L);
        Quantity quantity = new Quantity(10);
        int newStockLevel = 55;
        StockReplenishedEvent event = new StockReplenishedEvent(storeId, productId, quantity, newStockLevel, Instant.now());

        // When
        listener.handleStockReplenished(event);

        // Then
        assertThat(logAppender.list)
                .extracting(ILoggingEvent::getFormattedMessage)
                .anySatisfy(message -> {
                    assertThat(message).contains("Stock replenished audit");
                    assertThat(message).contains("storeId=1");
                    assertThat(message).contains("productId=101");
                    assertThat(message).contains("quantity=10");
                    assertThat(message).contains("newStockLevel=55");
                });
    }
}