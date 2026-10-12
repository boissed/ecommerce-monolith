package com.ecommerce.order.domain;

import com.ecommerce.order.domain.event.OrderCancelledEvent;
import com.ecommerce.order.domain.event.OrderConfirmedEvent;
import com.ecommerce.order.domain.exception.OrderStateException;
import com.ecommerce.order.domain.exception.OrderValidationException;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.DomainEvent;
import com.ecommerce.shared.domain.Money;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Order {

    private OrderId id;
    private CustomerId customerId;
    private List<OrderItem> items;
    private OrderStatus status;
    private Money totalAmount;
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    // Private constructor - use factory method
    private Order() {
    }

    // Factory method (creates new Order)
    public static Order create(CustomerId customerId, List<OrderItem> items) {
        validateCustomerId(customerId);
        validateItems(items);

        Order order = new Order();
        order.id = OrderId.generate();
        order.customerId = customerId;
        order.items = new ArrayList<>(items);
        order.status = OrderStatus.PENDING;
        order.calculateTotal();
        return order;
    }

    // Reconstitution method for persistence/infrastructure layer
    public static Order reconstitute(OrderId id, CustomerId customerId, List<OrderItem> items,
                                     OrderStatus status) {
        validateCustomerId(customerId);
        validateItems(items);

        Order order = new Order();
        order.id = id;
        order.customerId = customerId;
        order.items = new ArrayList<>(items);
        order.status = status;
        order.calculateTotal();
        return order;
    }

    // Business logic: Confirm the order (idempotent)
    public void confirm() {
        // Idempotent: If already confirmed, do nothing
        if (status == OrderStatus.CONFIRMED) {
            return;
        }

        // Prevent confirming a canceled order
        if (status == OrderStatus.CANCELLED) {
            throw new OrderStateException("Cannot confirm cancelled order");
        }

        this.status = OrderStatus.CONFIRMED;
        registerEvent(new OrderConfirmedEvent(this.id));
    }

    // Business logic: Cancel the order (idempotent)
    public void cancel() {
        // Idempotent: If already cancelled, do nothing
        if (status == OrderStatus.CANCELLED) {
            return;
        }

        // Prevent cancelling a confirmed order
        if (status == OrderStatus.CONFIRMED) {
            throw new OrderStateException("Cannot cancel confirmed order");
        }

        this.status = OrderStatus.CANCELLED;
        registerEvent(new OrderCancelledEvent(this.id));
    }

    private static void validateCustomerId(CustomerId customerId) {
        if (customerId == null) {
            throw new OrderValidationException("Customer ID cannot be null");
        }
    }

    private static void validateItems(List<OrderItem> items) {
        if (items == null) {
            throw new OrderValidationException("Items cannot be null");
        }
        if (items.isEmpty()) {
            throw new OrderValidationException("Order must have at least one item");
        }
    }

    private void calculateTotal() {
        this.totalAmount = items.stream()
                .map(OrderItem::subtotal)
                .reduce(Money.ZERO, Money::add);
    }

    private void registerEvent(DomainEvent event) {
        this.domainEvents.add(event);
    }

    // Getters (read-only access)
    public OrderId id() {
        return id;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public List<OrderItem> items() {
        return Collections.unmodifiableList(items);
    }

    public OrderStatus status() {
        return status;
    }

    public Money totalAmount() {
        return totalAmount;
    }

    public List<DomainEvent> domainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}