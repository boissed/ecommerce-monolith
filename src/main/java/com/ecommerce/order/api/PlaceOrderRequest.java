package com.ecommerce.order.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record PlaceOrderRequest(
        @NotNull(message = "Customer ID cannot be null")
        @Positive(message = "Customer ID must be positive")
        Long customerId,

        @NotEmpty(message = "Order must have at least one item")
        @Valid
        List<PlaceOrderItemRequest> items
) {}
