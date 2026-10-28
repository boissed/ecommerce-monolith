package com.ecommerce.customer.application;

import com.ecommerce.customer.domain.Customer;
import com.ecommerce.shared.domain.CustomerId;

public record CustomerResponse(
        CustomerId id,
        String email,
        String fullName
) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.id(),
                customer.email(),
                customer.fullName()
        );
    }
}