package com.ecommerce.inventory.application;

import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.StoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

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
}