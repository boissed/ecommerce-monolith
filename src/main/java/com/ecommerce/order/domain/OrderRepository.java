package com.ecommerce.order.domain;

import com.ecommerce.shared.domain.CustomerId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(OrderId orderId);
    Page<Order> findByCustomerId(CustomerId customerId, Pageable pageable);
    Page<Order> findByCustomerIdAndStatus(CustomerId customerId, OrderStatus status, Pageable pageable);
}