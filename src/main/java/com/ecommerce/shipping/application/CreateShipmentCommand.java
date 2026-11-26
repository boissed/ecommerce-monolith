package com.ecommerce.shipping.application;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.CustomerId;

public record CreateShipmentCommand(
        StoreId storeId,
        CustomerId customerId,
        String deliveryAddress
) {
}