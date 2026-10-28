package com.ecommerce.customer.application;

import com.ecommerce.shared.domain.CustomerId;

public record GetCustomerByIdQuery(CustomerId customerId) {
}
