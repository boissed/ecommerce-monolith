package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.InventoryRepository;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.StoreRepository;
import com.ecommerce.inventory.domain.event.StockReducedEvent;
import com.ecommerce.inventory.domain.event.StockReplenishedEvent;
import com.ecommerce.shared.domain.ProductId;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryApplicationServiceImpl implements InventoryApplicationService {

    private final InventoryRepository inventoryRepository;
    private final StoreRepository storeRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public InventoryId initializeInventory(InitializeInventoryCommand command) {
        storeRepository.findById(command.storeId())
                .orElseThrow(() -> new StoreNotFoundException(command.storeId()));
        if (inventoryRepository.existsByStoreIdAndProductId(command.storeId(), command.productId())) {
            throw new InventoryAlreadyExistsException(command.storeId(), command.productId());
        }
        Inventory inventory = Inventory.create(
                command.storeId(),
                command.productId(),
                command.initialStock()
        );
        Inventory savedInventory = inventoryRepository.save(inventory);
        return savedInventory.id();
    }

    @Override
    public StockOperationResponse replenishStock(ReplenishStockCommand command) {
        Inventory inventory = inventoryRepository.findByStoreIdAndProductId(command.storeId(), command.productId())
                .orElseThrow(() -> new InventoryNotFoundException(command.storeId(), command.productId()));
        inventory.replenishStock(command.quantity());
        inventoryRepository.save(inventory);
        eventPublisher.publishEvent(new StockReplenishedEvent(
                inventory.storeId(),
                inventory.productId(),
                command.quantity(),
                inventory.productInventory()
        ));
        return StockOperationResponse.of(
                inventory.storeId(),
                inventory.productId(),
                command.quantity(),
                inventory.productInventory()
        );
    }

    @Override
    public StockOperationResponse reduceStock(ReduceStockCommand command) {
        Inventory inventory = inventoryRepository.findByStoreIdAndProductIdForUpdate(command.storeId(), command.productId())
                .orElseThrow(() -> new InventoryNotFoundException(command.storeId(), command.productId()));
        inventory.reduceStock(command.quantity());
        inventoryRepository.save(inventory);
        eventPublisher.publishEvent(new StockReducedEvent(
                inventory.storeId(),
                inventory.productId(),
                command.quantity(),
                inventory.productInventory()
        ));
        return StockOperationResponse.of(
                inventory.storeId(),
                inventory.productId(),
                command.quantity(),
                inventory.productInventory()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isStockAvailable(CheckStockAvailabilityQuery query) {
        Inventory inventory = inventoryRepository.findByStoreIdAndProductId(query.storeId(), query.productId())
                .orElseThrow(() -> new InventoryNotFoundException(query.storeId(), query.productId()));
        return inventory.isAvailable(query.quantity());
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventory(GetInventoryQuery query) {
        Inventory inventory = inventoryRepository.findByStoreIdAndProductId(query.storeId(), query.productId())
                .orElseThrow(() -> new InventoryNotFoundException(query.storeId(), query.productId()));
        return InventoryResponse.from(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryById(GetInventoryByIdQuery query) {
        Inventory inventory = inventoryRepository.findById(query.inventoryId())
                .orElseThrow(() -> new InventoryNotFoundException(String.format("Inventory not found with id: %d", query.inventoryId().value())));
        return InventoryResponse.from(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getInventoryByStore(StoreId storeId) {
        return inventoryRepository.findByStoreId(storeId).stream()
                .map(InventoryResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getInventoryByProduct(ProductId productId) {
        return inventoryRepository.findByProductId(productId).stream()
                .map(InventoryResponse::from)
                .toList();
    }
}