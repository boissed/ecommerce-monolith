package com.ecommerce.order.application;

import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.shared.domain.CustomerId;
import org.springframework.data.domain.Pageable;

public record ListCustomerOrdersQuery(
        CustomerId customerId,
        OrderStatus statusFilter,
        Pageable pageable
) {
}
