package com.ecommerce.order.infrastructure;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderId;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.OrderRepository;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.infrastructure.persistence.OrderItemId;
import com.ecommerce.order.infrastructure.persistence.OrderItemJpaEntity;
import com.ecommerce.order.infrastructure.persistence.OrderJpaEntity;
import com.ecommerce.order.infrastructure.persistence.SpringDataJpaOrderRepository;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private static final Long DEFAULT_STORE_ID = 1L;

    private final SpringDataJpaOrderRepository jpaRepository;

    @Override
    public Order save(Order order) {
        Long numericId = tryParseNumericId(order.id());

        OrderJpaEntity entity;
        if (numericId != null && jpaRepository.existsById(numericId)) {
            entity = jpaRepository.findByIdWithItems(numericId)
                    .orElseGet(OrderJpaEntity::new);
        } else {
            entity = new OrderJpaEntity();
            entity.setOrderTms(Instant.now());
            entity.setStoreId(DEFAULT_STORE_ID);
        }

        entity.setCustomerId(order.customerId().value());
        entity.setOrderStatus(toDbStatus(order.status()));

        // Map items
        entity.getItems().clear();
        long lineItemId = 1L;
        for (OrderItem item : order.items()) {
            OrderItemJpaEntity itemEntity = new OrderItemJpaEntity();
            itemEntity.setId(new OrderItemId(entity.getId(), lineItemId++));
            itemEntity.setProductId(item.productId().value());
            itemEntity.setUnitPrice(item.price().amount());
            itemEntity.setQuantity(item.quantity().value());
            entity.addItem(itemEntity);
        }

        OrderJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Order> findById(OrderId orderId) {
        Long numericId = tryParseNumericId(orderId);
        if (numericId == null) {
            return Optional.empty();
        }
        return jpaRepository.findByIdWithItems(numericId).map(this::toDomain);
    }

    @Override
    public Page<Order> findByCustomerId(CustomerId customerId, Pageable pageable) {
        return jpaRepository.findByCustomerId(customerId.value(), pageable).map(this::toDomain);
    }

    @Override
    public Page<Order> findByCustomerIdAndStatus(CustomerId customerId, OrderStatus status, Pageable pageable) {
        return jpaRepository.findByCustomerIdAndOrderStatus(customerId.value(), toDbStatus(status), pageable).map(this::toDomain);
    }

    private Order toDomain(OrderJpaEntity entity) {
        List<OrderItem> items = entity.getItems().stream()
                .map(item -> new OrderItem(
                        new ProductId(item.getProductId()),
                        new Money(item.getUnitPrice()),
                        new Quantity(item.getQuantity())
                ))
                .toList();

        return Order.reconstitute(
                new OrderId(String.valueOf(entity.getId())),
                new CustomerId(entity.getCustomerId()),
                items,
                fromDbStatus(entity.getOrderStatus())
        );
    }

    private String toDbStatus(OrderStatus status) {
        return switch (status) {
            case PENDING -> "OPEN";
            case CONFIRMED -> "PAID";
            case CANCELLED -> "CANCELLED";
        };
    }

    private OrderStatus fromDbStatus(String dbStatus) {
        return switch (dbStatus) {
            case "OPEN" -> OrderStatus.PENDING;
            case "PAID", "COMPLETE", "SHIPPED" -> OrderStatus.CONFIRMED;
            case "CANCELLED", "REFUNDED" -> OrderStatus.CANCELLED;
            default -> OrderStatus.PENDING;
        };
    }

    private Long tryParseNumericId(OrderId orderId) {
        if (orderId == null || orderId.value() == null) {
            return null;
        }
        try {
            return Long.parseLong(orderId.value());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
