package com.ecommerce.order.infrasctucture;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.OrderRepository;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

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
    @DisplayName("Should save a new order and find it by OrderId")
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
}
