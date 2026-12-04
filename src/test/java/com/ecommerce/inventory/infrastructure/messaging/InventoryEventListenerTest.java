package com.ecommerce.inventory.infrastructure.messaging;

import com.ecommerce.inventory.application.InventoryApplicationService;
import com.ecommerce.inventory.application.ReduceStockCommand;
import com.ecommerce.inventory.application.ReplenishStockCommand;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.order.application.GetOrderQuery;
import com.ecommerce.order.application.OrderDTO;
import com.ecommerce.order.application.OrderItemDTO;
import com.ecommerce.order.application.OrderService;
import com.ecommerce.order.domain.OrderId;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.domain.event.OrderCancelledEvent;
import com.ecommerce.order.domain.event.OrderConfirmedEvent;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryEventListener Unit Tests")
class InventoryEventListenerTest {

    @Mock
    private InventoryApplicationService inventoryService;

    @Mock
    private OrderService orderService;

    private InventoryEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new InventoryEventListener(inventoryService, orderService);
    }

    @Test
    @DisplayName("1.1 - Should reduce inventory stock for each order item when OrderConfirmedEvent is handled")
    void should_reduce_inventory_stock_when_order_confirmed() {
        // Given
        OrderId orderId = new OrderId("1001");
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(50L);
        OrderConfirmedEvent event = new OrderConfirmedEvent(orderId);

        List<OrderItemDTO> items = List.of(
                new OrderItemDTO(
                        new ProductId(101L),
                        "Product A",
                        new Money(new BigDecimal("20.00")),
                        new Quantity(2),
                        new Money(new BigDecimal("40.00"))
                ),
                new OrderItemDTO(
                        new ProductId(102L),
                        "Product B",
                        new Money(new BigDecimal("15.00")),
                        new Quantity(3),
                        new Money(new BigDecimal("45.00"))
                )
        );

        OrderDTO orderDTO = new OrderDTO(
                orderId,
                customerId,
                storeId,
                OrderStatus.CONFIRMED,
                new Money(new BigDecimal("85.00")),
                items
        );

        when(orderService.getOrderDetails(any(GetOrderQuery.class))).thenReturn(orderDTO);

        // When
        listener.handleOrderConfirmed(event);

        // Then
        verify(orderService).getOrderDetails(new GetOrderQuery(orderId, null));

        ArgumentCaptor<ReduceStockCommand> commandCaptor = ArgumentCaptor.forClass(ReduceStockCommand.class);
        verify(inventoryService, times(2)).reduceStock(commandCaptor.capture());

        List<ReduceStockCommand> capturedCommands = commandCaptor.getAllValues();
        assertThat(capturedCommands).hasSize(2);

        ReduceStockCommand firstCommand = capturedCommands.get(0);
        assertThat(firstCommand.storeId()).isEqualTo(storeId);
        assertThat(firstCommand.productId()).isEqualTo(new ProductId(101L));
        assertThat(firstCommand.quantity()).isEqualTo(new Quantity(2));

        ReduceStockCommand secondCommand = capturedCommands.get(1);
        assertThat(secondCommand.storeId()).isEqualTo(storeId);
        assertThat(secondCommand.productId()).isEqualTo(new ProductId(102L));
        assertThat(secondCommand.quantity()).isEqualTo(new Quantity(3));
    }

    @Test
    @DisplayName("1.2 - Should replenish inventory stock for each order item when OrderCancelledEvent is handled")
    void should_replenish_inventory_stock_when_order_cancelled() {
        // Given
        OrderId orderId = new OrderId("1002");
        StoreId storeId = new StoreId(1L);
        CustomerId customerId = new CustomerId(50L);
        OrderCancelledEvent event = new OrderCancelledEvent(orderId);

        List<OrderItemDTO> items = List.of(
                new OrderItemDTO(
                        new ProductId(201L),
                        "Product X",
                        new Money(new BigDecimal("30.00")),
                        new Quantity(1),
                        new Money(new BigDecimal("30.00"))
                ),
                new OrderItemDTO(
                        new ProductId(202L),
                        "Product Y",
                        new Money(new BigDecimal("10.00")),
                        new Quantity(4),
                        new Money(new BigDecimal("40.00"))
                )
        );

        OrderDTO orderDTO = new OrderDTO(
                orderId,
                customerId,
                storeId,
                OrderStatus.CANCELLED,
                new Money(new BigDecimal("70.00")),
                items
        );

        when(orderService.getOrderDetails(any(GetOrderQuery.class))).thenReturn(orderDTO);

        // When
        listener.handleOrderCancelled(event);

        // Then
        verify(orderService).getOrderDetails(new GetOrderQuery(orderId, null));

        ArgumentCaptor<ReplenishStockCommand> commandCaptor = ArgumentCaptor.forClass(ReplenishStockCommand.class);
        verify(inventoryService, times(2)).replenishStock(commandCaptor.capture());

        List<ReplenishStockCommand> capturedCommands = commandCaptor.getAllValues();
        assertThat(capturedCommands).hasSize(2);

        ReplenishStockCommand firstCommand = capturedCommands.get(0);
        assertThat(firstCommand.storeId()).isEqualTo(storeId);
        assertThat(firstCommand.productId()).isEqualTo(new ProductId(201L));
        assertThat(firstCommand.quantity()).isEqualTo(new Quantity(1));

        ReplenishStockCommand secondCommand = capturedCommands.get(1);
        assertThat(secondCommand.storeId()).isEqualTo(storeId);
        assertThat(secondCommand.productId()).isEqualTo(new ProductId(202L));
        assertThat(secondCommand.quantity()).isEqualTo(new Quantity(4));
    }
}