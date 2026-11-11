package com.ecommerce.inventory.application;

import java.math.BigDecimal;

public record CreateStoreCommand(
        String storeName,
        String webAddress,
        String physicalAddress,
        BigDecimal latitude,
        BigDecimal longitude
) {
}
