package com.ecommerce.customer.application;

import com.ecommerce.shared.domain.CustomerId;

public record UpdateCustomerProfileCommand(
        CustomerId customerId,
        String email,
        String fullName
) {
}
