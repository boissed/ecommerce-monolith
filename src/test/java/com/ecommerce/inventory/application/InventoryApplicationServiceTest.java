package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.InventoryRepository;
import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.StoreRepository;
import com.ecommerce.inventory.domain.event.StockReducedEvent;
import com.ecommerce.inventory.domain.event.StockReplenishedEvent;
import com.ecommerce.inventory.domain.exception.InsufficientStockException;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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

    @Test
    @DisplayName("Should throw StoreNotFoundException when initializing inventory for non-existent store")
    void should_throw_exception_when_initializing_inventory_for_non_existent_store() {
        // Given
        StoreId nonExistentStoreId = new StoreId(999L);
        ProductId productId = new ProductId(100L);
        InitializeInventoryCommand command = new InitializeInventoryCommand(nonExistentStoreId, productId, 50);

        when(storeRepository.findById(nonExistentStoreId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> inventoryService.initializeInventory(command))
                .isInstanceOf(StoreNotFoundException.class)
                .hasMessageContaining("999");

        verify(storeRepository).findById(nonExistentStoreId);
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw InventoryAlreadyExistsException when inventory already exists for store and product")
    void should_throw_exception_when_inventory_already_exists() {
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
        when(inventoryRepository.existsByStoreIdAndProductId(storeId, productId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> inventoryService.initializeInventory(command))
                .isInstanceOf(InventoryAlreadyExistsException.class)
                .hasMessageContaining("1")
                .hasMessageContaining("100");

        verify(storeRepository).findById(storeId);
        verify(inventoryRepository).existsByStoreIdAndProductId(storeId, productId);
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should replenish stock successfully and return StockOperationResponse")
    void should_replenish_stock_successfully() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        InventoryId inventoryId = new InventoryId(10L);

        Inventory existingInventory = Inventory.reconstitute(inventoryId, storeId, productId, 20);
        when(inventoryRepository.findByStoreIdAndProductId(storeId, productId))
                .thenReturn(Optional.of(existingInventory));

        ReplenishStockCommand command = new ReplenishStockCommand(storeId, productId, new Quantity(30));

        // When
        StockOperationResponse response = inventoryService.replenishStock(command);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.storeId()).isEqualTo(storeId);
        assertThat(response.productId()).isEqualTo(productId);
        assertThat(response.quantity()).isEqualTo(new Quantity(30));
        assertThat(response.availableStock()).isEqualTo(50);

        assertThat(existingInventory.productInventory()).isEqualTo(50);
        verify(inventoryRepository).findByStoreIdAndProductId(storeId, productId);
        verify(inventoryRepository).save(existingInventory);
    }

    @Test
    @DisplayName("Should publish StockReplenishedEvent when stock is replenished")
    void should_publish_stock_replenished_event_when_stock_replenished() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        InventoryId inventoryId = new InventoryId(10L);

        Inventory existingInventory = Inventory.reconstitute(inventoryId, storeId, productId, 20);
        when(inventoryRepository.findByStoreIdAndProductId(storeId, productId))
                .thenReturn(Optional.of(existingInventory));

        ReplenishStockCommand command = new ReplenishStockCommand(storeId, productId, new Quantity(30));

        // When
        inventoryService.replenishStock(command);

        // Then
        ArgumentCaptor<StockReplenishedEvent> eventCaptor = ArgumentCaptor.forClass(StockReplenishedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());

        StockReplenishedEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.storeId()).isEqualTo(storeId);
        assertThat(publishedEvent.productId()).isEqualTo(productId);
        assertThat(publishedEvent.quantity()).isEqualTo(new Quantity(30));
        assertThat(publishedEvent.newStockLevel()).isEqualTo(50);
        assertThat(publishedEvent.occurredAt()).isNotNull();
    }

    @Test
    @DisplayName("Should throw InventoryNotFoundException when replenishing non-existent inventory")
    void should_throw_exception_when_replenishing_non_existent_inventory() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        when(inventoryRepository.findByStoreIdAndProductId(storeId, productId)).thenReturn(Optional.empty());

        ReplenishStockCommand command = new ReplenishStockCommand(storeId, productId, new Quantity(10));

        // When & Then
        assertThatThrownBy(() -> inventoryService.replenishStock(command))
                .isInstanceOf(InventoryNotFoundException.class)
                .hasMessageContaining("1")
                .hasMessageContaining("100");

        verify(inventoryRepository).findByStoreIdAndProductId(storeId, productId);
        verify(inventoryRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Should reduce stock successfully and return StockOperationResponse")
    void should_reduce_stock_successfully() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        InventoryId inventoryId = new InventoryId(10L);

        Inventory existingInventory = Inventory.reconstitute(inventoryId, storeId, productId, 50);
        when(inventoryRepository.findByStoreIdAndProductIdForUpdate(storeId, productId))
                .thenReturn(Optional.of(existingInventory));

        ReduceStockCommand command = new ReduceStockCommand(storeId, productId, new Quantity(20));

        // When
        StockOperationResponse response = inventoryService.reduceStock(command);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.storeId()).isEqualTo(storeId);
        assertThat(response.productId()).isEqualTo(productId);
        assertThat(response.quantity()).isEqualTo(new Quantity(20));
        assertThat(response.availableStock()).isEqualTo(30);

        assertThat(existingInventory.productInventory()).isEqualTo(30);
        verify(inventoryRepository).findByStoreIdAndProductIdForUpdate(storeId, productId);
        verify(inventoryRepository).save(existingInventory);
    }

    @Test
    @DisplayName("Should publish StockReducedEvent when stock is reduced")
    void should_publish_stock_reduced_event_when_stock_reduced() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        InventoryId inventoryId = new InventoryId(10L);

        Inventory existingInventory = Inventory.reconstitute(inventoryId, storeId, productId, 50);
        when(inventoryRepository.findByStoreIdAndProductIdForUpdate(storeId, productId))
                .thenReturn(Optional.of(existingInventory));

        ReduceStockCommand command = new ReduceStockCommand(storeId, productId, new Quantity(20));

        // When
        inventoryService.reduceStock(command);

        // Then
        ArgumentCaptor<StockReducedEvent> eventCaptor = ArgumentCaptor.forClass(StockReducedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());

        StockReducedEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.storeId()).isEqualTo(storeId);
        assertThat(publishedEvent.productId()).isEqualTo(productId);
        assertThat(publishedEvent.quantity()).isEqualTo(new Quantity(20));
        assertThat(publishedEvent.newStockLevel()).isEqualTo(30);
        assertThat(publishedEvent.occurredAt()).isNotNull();
    }

    @Test
    @DisplayName("Should throw InventoryNotFoundException when reducing non-existent inventory")
    void should_throw_exception_when_reducing_non_existent_inventory() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        when(inventoryRepository.findByStoreIdAndProductIdForUpdate(storeId, productId)).thenReturn(Optional.empty());

        ReduceStockCommand command = new ReduceStockCommand(storeId, productId, new Quantity(10));

        // When & Then
        assertThatThrownBy(() -> inventoryService.reduceStock(command))
                .isInstanceOf(InventoryNotFoundException.class)
                .hasMessageContaining("1")
                .hasMessageContaining("100");

        verify(inventoryRepository).findByStoreIdAndProductIdForUpdate(storeId, productId);
        verify(inventoryRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Should throw InsufficientStockException when reducing more stock than available")
    void should_throw_exception_when_stock_is_insufficient() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        InventoryId inventoryId = new InventoryId(10L);

        Inventory existingInventory = Inventory.reconstitute(inventoryId, storeId, productId, 10);
        when(inventoryRepository.findByStoreIdAndProductIdForUpdate(storeId, productId))
                .thenReturn(Optional.of(existingInventory));

        ReduceStockCommand command = new ReduceStockCommand(storeId, productId, new Quantity(20));

        // When & Then
        assertThatThrownBy(() -> inventoryService.reduceStock(command))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("available 10")
                .hasMessageContaining("requested 20");

        verify(inventoryRepository).findByStoreIdAndProductIdForUpdate(storeId, productId);
        verify(inventoryRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Should return true when requested quantity is available in stock")
    void should_return_true_when_stock_is_available() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        Inventory inventory = Inventory.reconstitute(new InventoryId(10L), storeId, productId, 50);

        when(inventoryRepository.findByStoreIdAndProductId(storeId, productId))
                .thenReturn(Optional.of(inventory));

        CheckStockAvailabilityQuery query = new CheckStockAvailabilityQuery(storeId, productId, new Quantity(20));

        // When
        boolean available = inventoryService.isStockAvailable(query);

        // Then
        assertThat(available).isTrue();
        verify(inventoryRepository).findByStoreIdAndProductId(storeId, productId);
    }

    @Test
    @DisplayName("Should return false when requested quantity is not available in stock")
    void should_return_false_when_stock_is_not_available() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        Inventory inventory = Inventory.reconstitute(new InventoryId(10L), storeId, productId, 10);

        when(inventoryRepository.findByStoreIdAndProductId(storeId, productId))
                .thenReturn(Optional.of(inventory));

        CheckStockAvailabilityQuery query = new CheckStockAvailabilityQuery(storeId, productId, new Quantity(20));

        // When
        boolean available = inventoryService.isStockAvailable(query);

        // Then
        assertThat(available).isFalse();
        verify(inventoryRepository).findByStoreIdAndProductId(storeId, productId);
    }

    @Test
    @DisplayName("Should throw InventoryNotFoundException when checking availability for non-existent inventory")
    void should_throw_exception_when_checking_availability_for_non_existent_inventory() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        when(inventoryRepository.findByStoreIdAndProductId(storeId, productId)).thenReturn(Optional.empty());

        CheckStockAvailabilityQuery query = new CheckStockAvailabilityQuery(storeId, productId, new Quantity(10));

        // When & Then
        assertThatThrownBy(() -> inventoryService.isStockAvailable(query))
                .isInstanceOf(InventoryNotFoundException.class)
                .hasMessageContaining("1")
                .hasMessageContaining("100");

        verify(inventoryRepository).findByStoreIdAndProductId(storeId, productId);
    }

    @Test
    @DisplayName("Should return InventoryResponse when inventory exists by store and product")
    void should_get_inventory_by_store_and_product() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        InventoryId inventoryId = new InventoryId(10L);

        Inventory inventory = Inventory.reconstitute(inventoryId, storeId, productId, 45);
        when(inventoryRepository.findByStoreIdAndProductId(storeId, productId))
                .thenReturn(Optional.of(inventory));

        GetInventoryQuery query = new GetInventoryQuery(storeId, productId);

        // When
        InventoryResponse response = inventoryService.getInventory(query);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(inventoryId);
        assertThat(response.storeId()).isEqualTo(storeId);
        assertThat(response.productId()).isEqualTo(productId);
        assertThat(response.productInventory()).isEqualTo(45);

        verify(inventoryRepository).findByStoreIdAndProductId(storeId, productId);
    }

    @Test
    @DisplayName("Should throw InventoryNotFoundException when inventory not found by store and product")
    void should_throw_exception_when_inventory_not_found_by_store_and_product() {
        // Given
        StoreId storeId = new StoreId(1L);
        ProductId productId = new ProductId(100L);
        when(inventoryRepository.findByStoreIdAndProductId(storeId, productId)).thenReturn(Optional.empty());

        GetInventoryQuery query = new GetInventoryQuery(storeId, productId);

        // When & Then
        assertThatThrownBy(() -> inventoryService.getInventory(query))
                .isInstanceOf(InventoryNotFoundException.class)
                .hasMessageContaining("1")
                .hasMessageContaining("100");

        verify(inventoryRepository).findByStoreIdAndProductId(storeId, productId);
    }

    @Test
    @DisplayName("Should return list of InventoryResponse for a given store")
    void should_list_inventory_by_store() {
        // Given
        StoreId storeId = new StoreId(1L);
        Inventory inv1 = Inventory.reconstitute(new InventoryId(10L), storeId, new ProductId(101L), 30);
        Inventory inv2 = Inventory.reconstitute(new InventoryId(11L), storeId, new ProductId(102L), 15);

        when(inventoryRepository.findByStoreId(storeId)).thenReturn(List.of(inv1, inv2));

        // When
        List<InventoryResponse> results = inventoryService.getInventoryByStore(storeId);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).productId()).isEqualTo(new ProductId(101L));
        assertThat(results.get(0).productInventory()).isEqualTo(30);
        assertThat(results.get(1).productId()).isEqualTo(new ProductId(102L));
        assertThat(results.get(1).productInventory()).isEqualTo(15);

        verify(inventoryRepository).findByStoreId(storeId);
    }

    @Test
    @DisplayName("Should return list of InventoryResponse for a given product")
    void should_list_inventory_by_product() {
        // Given
        ProductId productId = new ProductId(100L);
        Inventory inv1 = Inventory.reconstitute(new InventoryId(10L), new StoreId(1L), productId, 40);
        Inventory inv2 = Inventory.reconstitute(new InventoryId(12L), new StoreId(2L), productId, 25);

        when(inventoryRepository.findByProductId(productId)).thenReturn(List.of(inv1, inv2));

        // When
        List<InventoryResponse> results = inventoryService.getInventoryByProduct(productId);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).storeId()).isEqualTo(new StoreId(1L));
        assertThat(results.get(0).productInventory()).isEqualTo(40);
        assertThat(results.get(1).storeId()).isEqualTo(new StoreId(2L));
        assertThat(results.get(1).productInventory()).isEqualTo(25);

        verify(inventoryRepository).findByProductId(productId);
    }
}