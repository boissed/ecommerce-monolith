package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.InventoryRepository;
import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.StoreRepository;
import com.ecommerce.shared.domain.ProductId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Inventory Application Service - Unit Tests")
class InventoryApplicationServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private InventoryApplicationService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryApplicationServiceImpl(
                inventoryRepository,
                storeRepository,
                eventPublisher
        );
    }

    @Test
    @DisplayName("Should initialize inventory successfully and return assigned InventoryId")
    void should_initialize_inventory_successfully() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        InitializeInventoryCommand command = new InitializeInventoryCommand(storeId, productId, 50);

        Store store = Store.reconstitute(
                storeId,
                "Downtown Store",
                "https://downtown.example.com",
                null,
                null,
                null,
                null
        );

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));
        when(inventoryRepository.existsByStoreIdAndProductId(storeId, productId)).thenReturn(false);

        InventoryId generatedId = new InventoryId(10L);
        when(inventoryRepository.save(any(Inventory.class))).thenAnswer(invocation -> {
            Inventory invToSave = invocation.getArgument(0);
            return Inventory.reconstitute(
                    generatedId,
                    invToSave.storeId(),
                    invToSave.productId(),
                    invToSave.productInventory()
            );
        });

        // When
        InventoryId actualId = inventoryService.initializeInventory(command);

        // Then
        assertThat(actualId).isEqualTo(generatedId);

        ArgumentCaptor<Inventory> inventoryCaptor = ArgumentCaptor.forClass(Inventory.class);
        verify(storeRepository).findById(storeId);
        verify(inventoryRepository).existsByStoreIdAndProductId(storeId, productId);
        verify(inventoryRepository).save(inventoryCaptor.capture());

        Inventory savedInventory = inventoryCaptor.getValue();
        assertThat(savedInventory.storeId()).isEqualTo(storeId);
        assertThat(savedInventory.productId()).isEqualTo(productId);
        assertThat(savedInventory.productInventory()).isEqualTo(50);
    }
}