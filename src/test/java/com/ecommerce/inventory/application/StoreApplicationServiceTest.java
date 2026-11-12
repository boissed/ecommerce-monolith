package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.StoreLogo;
import com.ecommerce.inventory.domain.StoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Store Application Service - Unit Tests")
class StoreApplicationServiceTest {

    @Mock
    private StoreRepository storeRepository;

    private StoreApplicationService storeService;

    @BeforeEach
    void setUp() {
        storeService = new StoreApplicationServiceImpl(storeRepository);
    }

    @Test
    @DisplayName("Should create store successfully and return assigned StoreId")
    void should_create_store_successfully() {
        // Given
        CreateStoreCommand command = new CreateStoreCommand(
                "Downtown Store",
                "https://downtown.example.com",
                "123 Main St, Cityville",
                new BigDecimal("40.7128"),
                new BigDecimal("-74.0060")
        );

        StoreId generatedId = new StoreId(1L);
        when(storeRepository.existsByName("Downtown Store")).thenReturn(false);
        when(storeRepository.save(any(Store.class))).thenAnswer(invocation -> {
            Store storeToSave = invocation.getArgument(0);
            return Store.reconstitute(
                    generatedId,
                    storeToSave.storeName(),
                    storeToSave.webAddress(),
                    storeToSave.physicalAddress(),
                    storeToSave.latitude(),
                    storeToSave.longitude(),
                    null
            );
        });

        // When
        StoreId actualId = storeService.createStore(command);

        // Then
        assertThat(actualId).isEqualTo(generatedId);

        ArgumentCaptor<Store> storeCaptor = ArgumentCaptor.forClass(Store.class);
        verify(storeRepository).existsByName("Downtown Store");
        verify(storeRepository).save(storeCaptor.capture());

        Store savedStore = storeCaptor.getValue();
        assertThat(savedStore.storeName()).isEqualTo("Downtown Store");
        assertThat(savedStore.webAddress()).isEqualTo("https://downtown.example.com");
        assertThat(savedStore.physicalAddress()).isEqualTo("123 Main St, Cityville");
        assertThat(savedStore.latitude()).isEqualByComparingTo("40.7128");
        assertThat(savedStore.longitude()).isEqualByComparingTo("-74.0060");
    }

    @Test
    @DisplayName("Should throw StoreAlreadyExistsException when store name already exists")
    void should_throw_exception_when_store_name_already_exists() {
        // Given
        CreateStoreCommand command = new CreateStoreCommand(
                "Downtown Store",
                "https://downtown.example.com",
                "123 Main St, Cityville",
                new BigDecimal("40.7128"),
                new BigDecimal("-74.0060")
        );

        when(storeRepository.existsByName("Downtown Store")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> storeService.createStore(command))
                .isInstanceOf(StoreAlreadyExistsException.class)
                .hasMessageContaining("Downtown Store");

        verify(storeRepository).existsByName("Downtown Store");
        verify(storeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should update store logo successfully and save updated entity")
    void should_update_store_logo_successfully() {
        // Given
        StoreId storeId = new StoreId(1L);
        Store existingStore = Store.reconstitute(
                storeId,
                "Downtown Store",
                "https://downtown.example.com",
                "123 Main St, Cityville",
                new BigDecimal("40.7128"),
                new BigDecimal("-74.0060"),
                null
        );

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(existingStore));

        byte[] logoContent = new byte[]{1, 2, 3, 4};
        UpdateStoreLogoCommand command = new UpdateStoreLogoCommand(
                storeId,
                logoContent,
                "image/png",
                "logo.png",
                "UTF-8"
        );

        // When
        storeService.updateStoreLogo(command);

        // Then
        assertThat(existingStore.logo()).isNotNull();
        assertThat(existingStore.logo().content()).isEqualTo(logoContent);
        assertThat(existingStore.logo().mimeType()).isEqualTo("image/png");
        assertThat(existingStore.logo().filename()).isEqualTo("logo.png");
        assertThat(existingStore.logo().charset()).isEqualTo("UTF-8");
        assertThat(existingStore.logo().lastUpdated()).isNotNull();

        verify(storeRepository).findById(storeId);
        verify(storeRepository).save(existingStore);
    }

    @Test
    @DisplayName("Should throw StoreNotFoundException when updating logo for non-existent store")
    void should_throw_exception_when_updating_logo_for_non_existent_store() {
        // Given
        StoreId nonExistentId = new StoreId(999L);
        when(storeRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        UpdateStoreLogoCommand command = new UpdateStoreLogoCommand(
                nonExistentId,
                new byte[]{1, 2, 3},
                "image/png",
                "logo.png",
                "UTF-8"
        );

        // When & Then
        assertThatThrownBy(() -> storeService.updateStoreLogo(command))
                .isInstanceOf(StoreNotFoundException.class)
                .hasMessageContaining("999");

        verify(storeRepository).findById(nonExistentId);
        verify(storeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should remove store logo successfully and save updated entity")
    void should_remove_store_logo_successfully() {
        // Given
        StoreId storeId = new StoreId(1L);
        StoreLogo logo = new StoreLogo(
                new byte[]{1, 2, 3},
                "image/png",
                "logo.png",
                "UTF-8",
                LocalDate.now()
        );
        Store existingStore = Store.reconstitute(
                storeId,
                "Downtown Store",
                "https://downtown.example.com",
                "123 Main St, Cityville",
                new BigDecimal("40.7128"),
                new BigDecimal("-74.0060"),
                logo
        );

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(existingStore));

        RemoveStoreLogoCommand command = new RemoveStoreLogoCommand(storeId);

        // When
        storeService.removeStoreLogo(command);

        // Then
        assertThat(existingStore.logo()).isNull();
        verify(storeRepository).findById(storeId);
        verify(storeRepository).save(existingStore);
    }

    @Test
    @DisplayName("Should throw StoreNotFoundException when removing logo for non-existent store")
    void should_throw_exception_when_removing_logo_for_non_existent_store() {
        // Given
        StoreId nonExistentId = new StoreId(999L);
        when(storeRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        RemoveStoreLogoCommand command = new RemoveStoreLogoCommand(nonExistentId);

        // When & Then
        assertThatThrownBy(() -> storeService.removeStoreLogo(command))
                .isInstanceOf(StoreNotFoundException.class)
                .hasMessageContaining("999");

        verify(storeRepository).findById(nonExistentId);
        verify(storeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should return StoreResponse when store exists by ID")
    void should_get_store_by_id_successfully() {
        // Given
        StoreId storeId = new StoreId(1L);
        StoreLogo logo = new StoreLogo(
                new byte[]{1, 2, 3},
                "image/png",
                "logo.png",
                "UTF-8",
                LocalDate.now()
        );
        Store store = Store.reconstitute(
                storeId,
                "Downtown Store",
                "https://downtown.example.com",
                "123 Main St, Cityville",
                new BigDecimal("40.7128"),
                new BigDecimal("-74.0060"),
                logo
        );

        when(storeRepository.findById(storeId)).thenReturn(Optional.of(store));

        GetStoreQuery query = new GetStoreQuery(storeId);

        // When
        StoreResponse response = storeService.getStore(query);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(storeId);
        assertThat(response.storeName()).isEqualTo("Downtown Store");
        assertThat(response.webAddress()).isEqualTo("https://downtown.example.com");
        assertThat(response.physicalAddress()).isEqualTo("123 Main St, Cityville");
        assertThat(response.latitude()).isEqualByComparingTo("40.7128");
        assertThat(response.longitude()).isEqualByComparingTo("-74.0060");
        assertThat(response.hasLogo()).isTrue();
        assertThat(response.logoFilename()).isEqualTo("logo.png");
        assertThat(response.logoMimeType()).isEqualTo("image/png");
    }

    @Test
    @DisplayName("Should throw StoreNotFoundException when store does not exist by ID")
    void should_throw_exception_when_store_not_found_by_id() {
        // Given
        StoreId nonExistentId = new StoreId(999L);
        when(storeRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        GetStoreQuery query = new GetStoreQuery(nonExistentId);

        // When & Then
        assertThatThrownBy(() -> storeService.getStore(query))
                .isInstanceOf(StoreNotFoundException.class)
                .hasMessageContaining("999");

        verify(storeRepository).findById(nonExistentId);
    }

    @Test
    @DisplayName("Should return StoreResponse when store exists by name")
    void should_get_store_by_name_successfully() {
        // Given
        StoreId storeId = new StoreId(1L);
        Store store = Store.reconstitute(
                storeId,
                "Downtown Store",
                "https://downtown.example.com",
                "123 Main St, Cityville",
                new BigDecimal("40.7128"),
                new BigDecimal("-74.0060"),
                null
        );

        when(storeRepository.findByName("Downtown Store")).thenReturn(Optional.of(store));

        // When
        StoreResponse response = storeService.getStoreByName("Downtown Store");

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(storeId);
        assertThat(response.storeName()).isEqualTo("Downtown Store");
        assertThat(response.webAddress()).isEqualTo("https://downtown.example.com");
        assertThat(response.physicalAddress()).isEqualTo("123 Main St, Cityville");
        assertThat(response.latitude()).isEqualByComparingTo("40.7128");
        assertThat(response.longitude()).isEqualByComparingTo("-74.0060");
        assertThat(response.hasLogo()).isFalse();

        verify(storeRepository).findByName("Downtown Store");
    }

    @Test
    @DisplayName("Should throw StoreNotFoundException when store does not exist by name")
    void should_throw_exception_when_store_not_found_by_name() {
        // Given
        String nonExistentName = "NonExistentStore";
        when(storeRepository.findByName(nonExistentName)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> storeService.getStoreByName(nonExistentName))
                .isInstanceOf(StoreNotFoundException.class)
                .hasMessageContaining(nonExistentName);

        verify(storeRepository).findByName(nonExistentName);
    }

    @Test
    @DisplayName("Should return list of StoreResponse for all stores")
    void should_list_all_stores() {
        // Given
        Store s1 = Store.reconstitute(
                new StoreId(1L),
                "Store One",
                "https://one.example.com",
                null,
                null,
                null,
                null
        );
        Store s2 = Store.reconstitute(
                new StoreId(2L),
                "Store Two",
                null,
                "456 Second St",
                null,
                null,
                null
        );

        when(storeRepository.findAll()).thenReturn(List.of(s1, s2));

        // When
        List<StoreResponse> stores = storeService.getAllStores();

        // Then
        assertThat(stores).hasSize(2);
        assertThat(stores.get(0).id()).isEqualTo(new StoreId(1L));
        assertThat(stores.get(0).storeName()).isEqualTo("Store One");
        assertThat(stores.get(1).id()).isEqualTo(new StoreId(2L));
        assertThat(stores.get(1).storeName()).isEqualTo("Store Two");

        verify(storeRepository).findAll();
    }
}