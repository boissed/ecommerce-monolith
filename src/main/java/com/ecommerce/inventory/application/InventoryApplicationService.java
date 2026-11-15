package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.InventoryId;

public interface InventoryApplicationService {
    InventoryId initializeInventory(InitializeInventoryCommand command);
    void replenishStock(ReplenishStockCommand command);
    void reduceStock(ReduceStockCommand command);
    boolean isStockAvailable(CheckStockAvailabilityQuery query);
    InventoryResponse getInventory(GetInventoryQuery query);
}