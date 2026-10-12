package com.ecommerce.order.infrastructure;

import com.ecommerce.order.domain.*;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(OrderRepositoryImpl.class)
class OrderRepositoryIntegrationTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    @DisplayName("IT-1: Should save a new order and find it by OrderId")
    void should_save_and_find_order_by_id() {
        // Given
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(10L), new Money(new BigDecimal("25.00")), new Quantity(2)),
                new OrderItem(new ProductId(20L), new Money(new BigDecimal("15.50")), new Quantity(1))
        );
        Order order = Order.create(customerId, items);

        // When
        Order savedOrder = orderRepository.save(order);
        Optional<Order> foundOrderOpt = orderRepository.findById(savedOrder.id());

        // Then
        assertThat(foundOrderOpt).isPresent();
        Order foundOrder = foundOrderOpt.get();
        assertThat(foundOrder.id()).isEqualTo(savedOrder.id());
        assertThat(foundOrder.customerId()).isEqualTo(customerId);
        assertThat(foundOrder.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(foundOrder.totalAmount()).isEqualTo(new Money(new BigDecimal("65.50")));
        assertThat(foundOrder.items()).hasSize(2);
    }

    @Test
    @DisplayName("IT-2: Should update order status when persisted")
    void should_update_order_status_when_persisted() {
        // Given: Persist a pending order
        CustomerId customerId = new CustomerId(1L);
        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(10L), new Money(new BigDecimal("25.00")),
                        new Quantity(2))
        );
        Order order = Order.create(customerId, items);
        Order savedOrder = orderRepository.save(order);
        assertThat(savedOrder.status()).isEqualTo(OrderStatus.PENDING);

        // When: Confirm order and persist update
        savedOrder.confirm();
        Order updatedOrder = orderRepository.save(savedOrder);

        // Then: Find by ID and verify updated status is CONFIRMED and ID is unchanged
        Optional<Order> foundOrderOpt = orderRepository.findById(updatedOrder.id());
        assertThat(foundOrderOpt).isPresent();
        Order foundOrder = foundOrderOpt.get();
        assertThat(foundOrder.id()).isEqualTo(savedOrder.id());
        assertThat(foundOrder.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(foundOrder.items()).hasSize(1);
    }

    @Test
    @DisplayName("IT-3: Should return empty Optional when order is not found by ID")
    void should_return_empty_when_order_not_found() {
        // Given: Non-existent numeric order ID and non-numeric order ID
        OrderId nonExistentNumericId = new OrderId("99999999");
        OrderId nonNumericId = new OrderId("non-existent-uuid-1234");

        // When
        Optional<Order> resultNumeric = orderRepository.findById(nonExistentNumericId);
        Optional<Order> resultNonNumeric = orderRepository.findById(nonNumericId);

        // Then
        assertThat(resultNumeric).isEmpty();
        assertThat(resultNonNumeric).isEmpty();
    }

    @Test
    @DisplayName("IT-4: Should find orders by customer ID with pagination")
    void should_find_orders_by_customer_id_paginated() {
        // Given: Use valid existing customer IDs (customer 1 and customer 2)
        CustomerId customerA = new CustomerId(1L);
        CustomerId customerB = new CustomerId(2L);

        long initialCountA = orderRepository.findByCustomerId(customerA, PageRequest.of(0, 1)).getTotalElements();

        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(10L), new Money(new BigDecimal("10.00")), new Quantity(1))
        );

        orderRepository.save(Order.create(customerA, items));
        orderRepository.save(Order.create(customerA, items));
        orderRepository.save(Order.create(customerA, items));
        orderRepository.save(Order.create(customerB, items));

        // When: Query all orders for Customer A
        Page<Order> allOrdersForA = orderRepository.findByCustomerId(customerA, PageRequest.of(0, 100));
        Page<Order> page0 = orderRepository.findByCustomerId(customerA, PageRequest.of(0, 2));

        // Then: Total count for Customer A increased by 3
        assertThat(allOrdersForA.getTotalElements()).isEqualTo(initialCountA + 3);
        assertThat(allOrdersForA.getContent()).allMatch(order -> order.customerId().equals(customerA));

        // Verify pagination parameters
        assertThat(page0.getSize()).isEqualTo(2);
        assertThat(page0.getContent()).hasSize(2);
        assertThat(page0.getContent()).allMatch(order -> order.customerId().equals(customerA));
    }

    @Test
    @DisplayName("IT-5: Should find orders by customer ID and status with pagination")
    void should_find_orders_by_customer_id_and_status() {
        // Given: Use valid existing customer ID
        CustomerId customerId = new CustomerId(1L);

        long initialConfirmedCount = orderRepository.findByCustomerIdAndStatus(
                customerId, OrderStatus.CONFIRMED, PageRequest.of(0, 1)
        ).getTotalElements();

        List<OrderItem> items = List.of(
                new OrderItem(new ProductId(10L), new Money(new BigDecimal("15.00")),
                        new Quantity(1))
        );

        // Create 1 pending order and 2 confirmed orders
        Order pendingOrder = Order.create(customerId, items);
        orderRepository.save(pendingOrder);

        Order confirmedOrder1 = Order.create(customerId, items);
        confirmedOrder1.confirm();
        orderRepository.save(confirmedOrder1);

        Order confirmedOrder2 = Order.create(customerId, items);
        confirmedOrder2.confirm();
        orderRepository.save(confirmedOrder2);

        // When: Query CONFIRMED orders for customer
        Page<Order> confirmedOrders = orderRepository.findByCustomerIdAndStatus(
                customerId, OrderStatus.CONFIRMED, PageRequest.of(0, 100)
        );

        // Then: Total confirmed count increased by 2, and all returned orders have CONFIRMED status
        assertThat(confirmedOrders.getTotalElements()).isEqualTo(initialConfirmedCount + 2);
        assertThat(confirmedOrders.getContent())
                .allMatch(order -> order.customerId().equals(customerId) && order.status() == OrderStatus.CONFIRMED);
    }
}
