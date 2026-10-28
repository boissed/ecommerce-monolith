package com.ecommerce.customer.application;

public record RegisterCustomerCommand(
        String email,
        String fullName
) {
}
