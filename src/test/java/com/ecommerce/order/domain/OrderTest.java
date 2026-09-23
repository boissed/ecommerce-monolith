package com.ecommerce.order.domain;

import com.ecommerce.order.domain.event.OrderCancelledEvent;
import com.ecommerce.order.domain.event.OrderConfirmedEvent;
import com.ecommerce.order.domain.exception.OrderStateException;
import com.ecommerce.order.domain.exception.OrderValidationException;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    // ========== Category 1: Order Creation ==========

    @Test
    void should_create_order_with_customer_and_items() {
        // Given
        CustomerId customerId = new CustomerId(1L);

        OrderItem item1 = new OrderItem(
                new ProductId(101L),
                new Money(BigDecimal.valueOf(10.00)),
                new Quantity(2)
        );

        OrderItem item2 = new OrderItem(
                new ProductId(102L),
                new Money(BigDecimal.valueOf(5.00)),
                new Quantity(3)
        );

        List<OrderItem> items = List.of(item1, item2);

        // When
        Order order = Order.create(customerId, items);

        // Then
        assertThat(order).isNotNull();
        assertThat(order.id()).isNotNull();
        assertThat(order.customerId()).isEqualTo(customerId);
        assertThat(order.items()).hasSize(2);
        assertThat(order.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.totalAmount()).isEqualTo(new Money(BigDecimal.valueOf(35.00))); // 10*2 + 5*3
    }

    @Test
    void should_throw_exception_when_creating_order_without_items() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> emptyItems = List.of();

        // When & Then
        assertThatThrownBy(() -> Order.create(customerId, emptyItems))
                .isInstanceOf(OrderValidationException.class)
                .hasMessage("Order must have at least one item");
    }

    @Test
    void should_throw_exception_when_customer_id_is_null() {
        // Given
        CustomerId nullCustomerId = null;

        OrderItem item = new OrderItem(
                new ProductId(101L),
                new Money(BigDecimal.valueOf(10.00)),
                new Quantity(1)
        );

        List<OrderItem> items = List.of(item);

        // When & Then
        assertThatThrownBy(() -> Order.create(nullCustomerId, items))
                .isInstanceOf(OrderValidationException.class)
                .hasMessage("Customer ID cannot be null");
    }

    @Test
    void should_calculate_total_correctly() {
        // Given
        CustomerId customerId = new CustomerId(1L);

        OrderItem item1 = new OrderItem(
                new ProductId(101L),
                new Money(BigDecimal.valueOf(25.50)),
                new Quantity(3)
        );

        OrderItem item2 = new OrderItem(
                new ProductId(102L),
                new Money(BigDecimal.valueOf(10.00)),
                new Quantity(2)
        );

        OrderItem item3 = new OrderItem(
                new ProductId(103L),
                new Money(BigDecimal.valueOf(5.75)),
                new Quantity(4)
        );

        List<OrderItem> items = List.of(item1, item2, item3);

        // When
        Order order = Order.create(customerId, items);

        // Then
        // item1: 25.50 * 3 = 76.50
        // item2: 10.00 * 2 = 20.00
        // item3:  5.75 * 4 = 23.00
        // Total:           119.50
        assertThat(order.totalAmount()).isEqualTo(new Money(BigDecimal.valueOf(119.50)));
    }

    // ========== Category 2: Order Items ==========

    @Test
    void should_create_order_item_with_valid_data() {
        // Given
        ProductId productId = new ProductId(101L);
        Money price = new Money(BigDecimal.valueOf(15.99));
        Quantity quantity = new Quantity(3);

        // When
        OrderItem orderItem = new OrderItem(productId, price, quantity);

        // Then
        assertThat(orderItem).isNotNull();
        assertThat(orderItem.productId()).isEqualTo(productId);
        assertThat(orderItem.price()).isEqualTo(price);
        assertThat(orderItem.quantity()).isEqualTo(quantity);
        assertThat(orderItem.subtotal()).isEqualTo(new Money(BigDecimal.valueOf(47.97))); // 15.99 * 3
    }

    // ========== Category 3: Order Lifecycle ==========

    @Test
    void should_confirm_pending_order() {
        // Given
        Order order = createPendingOrder();

        // When
        order.confirm();

        // Then
        assertThat(order.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.domainEvents()).hasSize(1);
        assertThat(order.domainEvents().get(0)).isInstanceOf(OrderConfirmedEvent.class);

        OrderConfirmedEvent event = (OrderConfirmedEvent) order.domainEvents().get(0);
        assertThat(event.orderId()).isEqualTo(order.id());
    }

    @Test
    void should_be_idempotent_when_confirming_already_confirmed_order() {
        // Given
        Order order = createConfirmedOrder();
        int eventCountBefore = order.domainEvents().size();

        // When
        order.confirm(); // Idempotent - no exception, no new event

        // Then
        assertThat(order.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.domainEvents()).hasSize(eventCountBefore); // No new event registered
    }

    @Test
    void should_throw_exception_when_confirming_cancelled_order() {
        // Given
        Order order = createCancelledOrder();

        // When & Then
        assertThatThrownBy(() -> order.confirm())
                .isInstanceOf(OrderStateException.class)
                .hasMessage("Cannot confirm cancelled order");
    }

    @Test
    void should_cancel_pending_order() {
        // Given
        Order order = createPendingOrder();

        // When
        order.cancel();

        // Then
        assertThat(order.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.domainEvents()).hasSize(1);
        assertThat(order.domainEvents().get(0)).isInstanceOf(OrderCancelledEvent.class);

        OrderCancelledEvent event = (OrderCancelledEvent) order.domainEvents().get(0);
        assertThat(event.orderId()).isEqualTo(order.id());
    }

    @Test
    void should_throw_exception_when_cancelling_confirmed_order() {
        // Given
        Order order = createConfirmedOrder();

        // When & Then
        assertThatThrownBy(() -> order.cancel())
                .isInstanceOf(OrderStateException.class)
                .hasMessage("Cannot cancel confirmed order");
    }

    @Test
    void should_be_idempotent_when_cancelling_already_cancelled_order() {
        // Given
        Order order = createCancelledOrder();
        int eventCountBefore = order.domainEvents().size();

        // When
        order.cancel(); // Idempotent - no exception, no new event

        // Then
        assertThat(order.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.domainEvents()).hasSize(eventCountBefore); // No new event registered
    }

    // ========== Helper methods ==========

    private Order createPendingOrder() {
        CustomerId customerId = new CustomerId(1L);
        OrderItem item = new OrderItem(
                new ProductId(101L),
                new Money(BigDecimal.valueOf(10.00)),
                new Quantity(2)
        );
        return Order.create(customerId, List.of(item));
    }

    private Order createConfirmedOrder() {
        Order order = createPendingOrder();
        order.confirm();
        return order;
    }

    private Order createCancelledOrder() {
        Order order = createPendingOrder();
        order.cancel();
        return order;
    }
}