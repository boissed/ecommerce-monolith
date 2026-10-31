package com.ecommerce.customer.api;

import com.ecommerce.customer.application.CustomerResponse;

public record CustomerResponseDto(
        Long id,
        String email,
        String fullName
) {

    public static CustomerResponseDto from(CustomerResponse response) {
        return new CustomerResponseDto(
                response.id().value(),
                response.email(),
                response.fullName()
        );
    }
}
