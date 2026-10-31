package com.ecommerce.customer.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCustomerProfileRequest(
        @NotBlank(message = "Email cannot be blank")
        @Email(message = "Email must be a valid format")
        @Size(max = 255, message = "Email cannot exceed 255 characters")
        String email,

        @NotBlank(message = "Full name cannot be blank")
        @Size(max = 255, message = "Full name cannot exceed 255 characters")
        String fullName
) {
}
