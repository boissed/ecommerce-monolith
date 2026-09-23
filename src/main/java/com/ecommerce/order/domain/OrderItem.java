package com.ecommerce.order.domain;

import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;

import java.util.Objects;

public record OrderItem(ProductId productId, Money price, Quantity quantity) {

    // Compact constructor - validation
    public OrderItem {
        Objects.requireNonNull(productId, "Product ID cannot be null");
        Objects.requireNonNull(price, "Price cannot be null");
        Objects.requireNonNull(quantity, "Quantity cannot be null");
    }

    // Business logic method
    public Money subtotal() {
        return price.multiply(quantity.value());
    }
}