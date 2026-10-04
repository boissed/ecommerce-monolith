package com.ecommerce.order.application;

import com.ecommerce.order.domain.*;
import com.ecommerce.order.domain.event.OrderConfirmedEvent;
import com.ecommerce.product.application.ProductService;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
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
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Order Application Service Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductService productService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(orderRepository, productService, eventPublisher);
    }

    @Test
    @DisplayName("should place order successfully and persist in PENDING status")
    void should_place_order_successfully() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        ProductId productId1 = new ProductId(101L);
        ProductId productId2 = new ProductId(102L);

        List<OrderItemCommand> items = List.of(
                new OrderItemCommand(productId1, new Quantity(2)),
                new OrderItemCommand(productId2, new Quantity(1))
        );

        PlaceOrderCommand command = new PlaceOrderCommand(customerId, items);

        when(productService.getProductPrices(List.of(productId1, productId2)))
                .thenReturn(Map.of(
                        productId1, new Money(new BigDecimal("10.00")),
                        productId2, new Money(new BigDecimal("25.00"))
                ));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        OrderId createdOrderId = orderService.placeOrder(command);

        // Then
        assertThat(createdOrderId).isNotNull();

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());

        Order savedOrder = orderCaptor.getValue();
        assertThat(savedOrder.customerId()).isEqualTo(customerId);
        assertThat(savedOrder.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(savedOrder.items()).hasSize(2);
        // Total: (2 * 10.00) + (1 * 25.00) = 45.00
        assertThat(savedOrder.totalAmount()).isEqualTo(new Money(new BigDecimal("45.00")));
    }

    @Test
    @DisplayName("should throw ProductNotFoundException when a product price is not found")
    void should_throw_exception_when_product_not_found() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        ProductId existingProductId = new ProductId(101L);
        ProductId missingProductId = new ProductId(999L);

        List<OrderItemCommand> items = List.of(
                new OrderItemCommand(existingProductId, new Quantity(1)),
                new OrderItemCommand(missingProductId, new Quantity(2))
        );

        PlaceOrderCommand command = new PlaceOrderCommand(customerId, items);

        // ProductService only returns the price for the existing product
        when(productService.getProductPrices(List.of(existingProductId, missingProductId)))
                .thenReturn(Map.of(
                        existingProductId, new Money(new BigDecimal("10.00"))
                ));

        // When & Then
        assertThatThrownBy(() -> orderService.placeOrder(command))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("999");

        // Verify order is never saved when product lookup fails
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("should confirm pending order, save changes, and publish OrderConfirmedEvent")
    void should_confirm_order_and_publish_event() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(101L), new Money(new BigDecimal("10.00")), new Quantity(2))
        );
        Order pendingOrder = Order.create(customerId, items);
        OrderId orderId = pendingOrder.id();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));

        ConfirmOrderCommand command = new ConfirmOrderCommand(orderId);

        // When
        orderService.confirmOrder(command);

        // Then
        assertThat(pendingOrder.status()).isEqualTo(OrderStatus.CONFIRMED);
        verify(orderRepository).save(pendingOrder);

        ArgumentCaptor<OrderConfirmedEvent> eventCaptor = ArgumentCaptor.forClass(OrderConfirmedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());

        OrderConfirmedEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.orderId()).isEqualTo(orderId);
    }
}
