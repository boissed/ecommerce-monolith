package com.ecommerce.order.application;

import com.ecommerce.order.domain.*;
import com.ecommerce.order.domain.event.OrderCancelledEvent;
import com.ecommerce.order.domain.event.OrderConfirmedEvent;
import com.ecommerce.order.domain.exception.OrderAccessDeniedException;
import com.ecommerce.order.domain.exception.OrderNotFoundException;
import com.ecommerce.order.domain.exception.OrderStateException;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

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

    @Test
    @DisplayName("should throw OrderNotFoundException when confirming non-existent order")
    void should_throw_exception_when_order_not_found() {
        // Given
        OrderId nonExistentOrderId = OrderId.generate();
        when(orderRepository.findById(nonExistentOrderId)).thenReturn(Optional.empty());

        ConfirmOrderCommand command = new ConfirmOrderCommand(nonExistentOrderId);

        // When & Then
        assertThatThrownBy(() -> orderService.confirmOrder(command))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining(nonExistentOrderId.value().toString());

        verify(orderRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("should be idempotent when confirming an already confirmed order and publish no new events")
    void should_be_idempotent_when_order_already_confirmed() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(101L), new Money(new BigDecimal("10.00")), new Quantity(2))
        );
        Order order = Order.create(customerId, items);
        order.confirm(); // Already confirmed
        order.clearDomainEvents();
        OrderId orderId = order.id();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        ConfirmOrderCommand command = new ConfirmOrderCommand(orderId);

        // When
        orderService.confirmOrder(command);

        // Then
        assertThat(order.status()).isEqualTo(OrderStatus.CONFIRMED);
        verify(orderRepository).save(order);
        // Since it was already confirmed, no new OrderConfirmedEvent should be registered or published
        verify(eventPublisher, never()).publishEvent(any(OrderConfirmedEvent.class));
    }

    @Test
    @DisplayName("should throw OrderStateException when attempting to confirm a cancelled order")
    void should_throw_exception_when_confirming_cancelled_order() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(101L), new Money(new BigDecimal("10.00")), new Quantity(2))
        );
        Order cancelledOrder = Order.create(customerId, items);
        cancelledOrder.cancel();
        cancelledOrder.clearDomainEvents();
        OrderId orderId = cancelledOrder.id();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(cancelledOrder));

        ConfirmOrderCommand command = new ConfirmOrderCommand(orderId);

        // When & Then
        assertThatThrownBy(() -> orderService.confirmOrder(command))
                .isInstanceOf(OrderStateException.class)
                .hasMessageContaining("Cannot confirm cancelled order");

        verify(eventPublisher, never()).publishEvent(any(OrderConfirmedEvent.class));
    }

    @Test
    @DisplayName("should cancel pending order, save changes, and publish OrderCancelledEvent")
    void should_cancel_order_and_publish_event() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(101L), new Money(new BigDecimal("10.00")), new Quantity(2))
        );
        Order pendingOrder = Order.create(customerId, items);
        OrderId orderId = pendingOrder.id();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));

        CancelOrderCommand command = new CancelOrderCommand(orderId, customerId, "Changed my mind");

        // When
        orderService.cancelOrder(command);

        // Then
        assertThat(pendingOrder.status()).isEqualTo(OrderStatus.CANCELLED);
        verify(orderRepository).save(pendingOrder);

        ArgumentCaptor<OrderCancelledEvent> eventCaptor = ArgumentCaptor.forClass(OrderCancelledEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());

        OrderCancelledEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.orderId()).isEqualTo(orderId);
    }

    @Test
    @DisplayName("should throw OrderAccessDeniedException when customer does not own the order")
    void should_throw_exception_when_customer_does_not_own_order() {
        // Given
        CustomerId orderOwnerId = new CustomerId(1L);
        CustomerId differentCustomerId = new CustomerId(2L);

        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(101L), new Money(new BigDecimal("10.00")), new Quantity(2))
        );
        Order pendingOrder = Order.create(orderOwnerId, items);
        OrderId orderId = pendingOrder.id();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));

        CancelOrderCommand command = new CancelOrderCommand(orderId, differentCustomerId, "Unauthorized cancel");

        // When & Then
        assertThatThrownBy(() -> orderService.cancelOrder(command))
                .isInstanceOf(OrderAccessDeniedException.class)
                .hasMessageContaining("does not have permission to modify order");

        verify(orderRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("should throw OrderNotFoundException when cancelling a non-existent order")
    void should_throw_exception_when_cancelling_non_existent_order() {
        // Given
        OrderId nonExistentOrderId = OrderId.generate();
        CustomerId customerId = new CustomerId(1L);

        when(orderRepository.findById(nonExistentOrderId)).thenReturn(Optional.empty());

        CancelOrderCommand command = new CancelOrderCommand(nonExistentOrderId, customerId, "Not needed");

        // When & Then
        assertThatThrownBy(() -> orderService.cancelOrder(command))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining(nonExistentOrderId.value().toString());

        verify(orderRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("should throw OrderStateException when attempting to cancel a confirmed order")
    void should_throw_exception_when_cancelling_confirmed_order() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(101L), new Money(new BigDecimal("10.00")), new Quantity(2))
        );
        Order confirmedOrder = Order.create(customerId, items);
        confirmedOrder.confirm();
        confirmedOrder.clearDomainEvents();
        OrderId orderId = confirmedOrder.id();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(confirmedOrder));

        CancelOrderCommand command = new CancelOrderCommand(orderId, customerId, "Want to cancel");

        // When & Then
        assertThatThrownBy(() -> orderService.cancelOrder(command))
                .isInstanceOf(OrderStateException.class)
                .hasMessageContaining("Cannot cancel confirmed order");

        verify(eventPublisher, never()).publishEvent(any(OrderCancelledEvent.class));
    }

    @Test
    @DisplayName("should be idempotent when cancelling an already cancelled order and publish no new events")
    void should_be_idempotent_when_order_already_cancelled() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(101L), new Money(new BigDecimal("10.00")), new Quantity(2))
        );
        Order cancelledOrder = Order.create(customerId, items);
        cancelledOrder.cancel(); // Cancelled in prior transaction
        cancelledOrder.clearDomainEvents(); // Past events already dispatched
        OrderId orderId = cancelledOrder.id();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(cancelledOrder));

        CancelOrderCommand command = new CancelOrderCommand(orderId, customerId, "Retry cancel");

        // When
        orderService.cancelOrder(command);

        // Then
        assertThat(cancelledOrder.status()).isEqualTo(OrderStatus.CANCELLED);
        verify(orderRepository).save(cancelledOrder);
        // No new OrderCancelledEvent should be published
        verify(eventPublisher, never()).publishEvent(any(OrderCancelledEvent.class));
    }

    @Test
    @DisplayName("should return order details enriched with product names for the owner")
    void should_return_order_details_for_owner() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        ProductId productId1 = new ProductId(101L);
        ProductId productId2 = new ProductId(102L);

        List<OrderItem> items = List.of(
                new OrderItem(productId1, new Money(new BigDecimal("10.00")), new Quantity(2)),
                new OrderItem(productId2, new Money(new BigDecimal("25.00")), new Quantity(1))
        );
        Order order = Order.create(customerId, items);
        OrderId orderId = order.id();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        when(productService.getProductNames(List.of(productId1, productId2)))
                .thenReturn(Map.of(
                        productId1, "Product A",
                        productId2, "Product B"
                ));

        GetOrderQuery query = new GetOrderQuery(orderId, customerId);

        // When
        OrderDTO orderDTO = orderService.getOrderDetails(query);

        // Then
        assertThat(orderDTO).isNotNull();
        assertThat(orderDTO.orderId()).isEqualTo(orderId);
        assertThat(orderDTO.customerId()).isEqualTo(customerId);
        assertThat(orderDTO.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(orderDTO.totalAmount()).isEqualTo(new Money(new BigDecimal("45.00")));
        assertThat(orderDTO.items()).hasSize(2);

        OrderItemDTO item1 = orderDTO.items().stream()
                .filter(i -> i.productId().equals(productId1))
                .findFirst()
                .orElseThrow();
        assertThat(item1.productName()).isEqualTo("Product A");
        assertThat(item1.price()).isEqualTo(new Money(new BigDecimal("10.00")));
        assertThat(item1.quantity()).isEqualTo(new Quantity(2));
        assertThat(item1.subtotal()).isEqualTo(new Money(new BigDecimal("20.00")));
    }

    @Test
    @DisplayName("should throw OrderNotFoundException when querying non-existent order")
    void should_throw_exception_when_querying_non_existent_order() {
        // Given
        OrderId nonExistentOrderId = OrderId.generate();
        CustomerId customerId = new CustomerId(1L);

        when(orderRepository.findById(nonExistentOrderId)).thenReturn(Optional.empty());

        GetOrderQuery query = new GetOrderQuery(nonExistentOrderId, customerId);

        // When & Then
        assertThatThrownBy(() -> orderService.getOrderDetails(query))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining(nonExistentOrderId.value().toString());

        verify(productService, never()).getProductNames(any());
    }

    @Test
    @DisplayName("should throw OrderAccessDeniedException when customer queries an order they do not own")
    void should_throw_exception_when_customer_does_not_own_queried_order() {
        // Given
        CustomerId ownerId = new CustomerId(1L);
        CustomerId differentCustomerId = new CustomerId(2L);

        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(101L), new Money(new BigDecimal("10.00")), new Quantity(2))
        );
        Order order = Order.create(ownerId, items);
        OrderId orderId = order.id();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        GetOrderQuery query = new GetOrderQuery(orderId, differentCustomerId);

        // When & Then
        assertThatThrownBy(() -> orderService.getOrderDetails(query))
                .isInstanceOf(OrderAccessDeniedException.class)
                .hasMessageContaining("does not have permission to modify order");

        verify(productService, never()).getProductNames(any());
    }

    @Test
    @DisplayName("should return paginated list of order summaries for a customer")
    void should_return_customer_orders() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(101L), new Money(new BigDecimal("10.00")), new Quantity(2))
        );
        Order order1 = Order.create(customerId, items);
        Order order2 = Order.create(customerId, items);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(List.of(order1, order2), pageable, 2);

        when(orderRepository.findByCustomerId(customerId, pageable)).thenReturn(orderPage);

        ListCustomerOrdersQuery query = new ListCustomerOrdersQuery(customerId, null, pageable);

        // When
        Page<OrderSummaryDTO> result = orderService.listCustomerOrders(query);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).hasSize(2);

        OrderSummaryDTO summary1 = result.getContent().get(0);
        assertThat(summary1.orderId()).isEqualTo(order1.id());
        assertThat(summary1.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(summary1.totalAmount()).isEqualTo(new Money(new BigDecimal("20.00")));
        assertThat(summary1.itemCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("should filter customer orders by status when statusFilter is provided")
    void should_filter_by_status() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(101L), new Money(new BigDecimal("10.00")), new Quantity(2))
        );
        Order confirmedOrder = Order.create(customerId, items);
        confirmedOrder.confirm();
        confirmedOrder.clearDomainEvents();

        Pageable pageable = PageRequest.of(0, 5);
        Page<Order> orderPage = new PageImpl<>(List.of(confirmedOrder), pageable, 1);

        when(orderRepository.findByCustomerIdAndStatus(customerId, OrderStatus.CONFIRMED, pageable))
                .thenReturn(orderPage);

        ListCustomerOrdersQuery query = new ListCustomerOrdersQuery(customerId, OrderStatus.CONFIRMED, pageable);

        // When
        Page<OrderSummaryDTO> result = orderService.listCustomerOrders(query);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).status()).isEqualTo(OrderStatus.CONFIRMED);

        verify(orderRepository).findByCustomerIdAndStatus(customerId, OrderStatus.CONFIRMED, pageable);
        verify(orderRepository, never()).findByCustomerId(any(), any());
    }

    @Test
    @DisplayName("should return empty page when customer has no orders")
    void should_return_empty_page_when_no_orders() {
        // Given
        CustomerId customerId = new CustomerId(99L);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(orderRepository.findByCustomerId(customerId, pageable)).thenReturn(emptyPage);

        ListCustomerOrdersQuery query = new ListCustomerOrdersQuery(customerId, null, pageable);

        // When
        Page<OrderSummaryDTO> result = orderService.listCustomerOrders(query);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.isEmpty()).isTrue();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();
    }
}

