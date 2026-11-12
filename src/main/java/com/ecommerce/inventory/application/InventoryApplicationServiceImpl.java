package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.InventoryRepository;
import com.ecommerce.inventory.domain.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}