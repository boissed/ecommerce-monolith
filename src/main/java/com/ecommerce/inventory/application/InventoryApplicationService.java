package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.domain.ProductId;
import java.util.List;

public interface InventoryApplicationService {
    InventoryId initializeInventory(InitializeInventoryCommand command);
    StockOperationResponse replenishStock(ReplenishStockCommand command);
    StockOperationResponse reduceStock(ReduceStockCommand command);
    boolean isStockAvailable(CheckStockAvailabilityQuery query);
    InventoryResponse getInventory(GetInventoryQuery query);
    InventoryResponse getInventoryById(GetInventoryByIdQuery query);
    List<InventoryResponse> getInventoryByStore(StoreId storeId);
    List<InventoryResponse> getInventoryByProduct(ProductId productId);
}