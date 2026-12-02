package com.ecommerce.shipping.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateShipmentRequest(
        @NotNull(message = "Store ID is required")
        Long storeId,

        @NotNull(message = "Customer ID is required")
        Long customerId,

        @NotBlank(message = "Delivery address is required")
        @Size(max = 512, message = "Delivery address cannot exceed 512 characters")
        String deliveryAddress
) {
}
