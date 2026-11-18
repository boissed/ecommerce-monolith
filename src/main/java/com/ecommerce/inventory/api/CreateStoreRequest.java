
package com.ecommerce.inventory.api;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateStoreRequest(
        @NotBlank(message = "Store name cannot be blank")
        @Size(max = 255, message = "Store name cannot exceed 255 characters")
        String storeName,

        @Size(max = 100, message = "Web address cannot exceed 100 characters")
        String webAddress,

        @Size(max = 512, message = "Physical address cannot exceed 512 characters")
        String physicalAddress,

        @DecimalMin(value = "-90.0", message = "Latitude must be between -90.0 and +90.0")
        @DecimalMax(value = "90.0", message = "Latitude must be between -90.0 and +90.0")
        BigDecimal latitude,

        @DecimalMin(value = "-180.0", message = "Longitude must be between -180.0 and +180.0")
        @DecimalMax(value = "180.0", message = "Longitude must be between -180.0 and +180.0")
        BigDecimal longitude
) {
}
