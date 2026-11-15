package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.StoreId;
import java.util.List;

public interface InventoryApplicationService {
    InventoryId initializeInventory(InitializeInventoryCommand command);
    void replenishStock(ReplenishStockCommand command);
    void reduceStock(ReduceStockCommand command);
    boolean isStockAvailable(CheckStockAvailabilityQuery query);
    InventoryResponse getInventory(GetInventoryQuery query);
    List<InventoryResponse> getInventoryByStore(StoreId storeId);
}