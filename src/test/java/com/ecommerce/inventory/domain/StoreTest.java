package com.ecommerce.inventory.domain;

import com.ecommerce.inventory.domain.exception.StoreValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Store Aggregate - Domain Unit Tests")
class StoreTest {

    @Test
    @DisplayName("Should create store with valid attributes without ID")
    void should_create_store_with_valid_attributes() {
        // Given
        String storeName = "Downtown Montreal Store";
        String webAddress = "https://montreal.store.com";
        String physicalAddress = "1234 Saint-Catherine St, Montreal, QC";
        BigDecimal latitude = new BigDecimal("45.5017");
        BigDecimal longitude = new BigDecimal("-73.5673");

        // When
        Store store = Store.create(
                storeName,
                webAddress,
                physicalAddress,
                latitude,
                longitude
        );

        // Then
        assertThat(store).isNotNull();
        assertThat(store.id()).isNull();
        assertThat(store.storeName()).isEqualTo(storeName);
        assertThat(store.webAddress()).isEqualTo(webAddress);
        assertThat(store.physicalAddress()).isEqualTo(physicalAddress);
        assertThat(store.latitude()).isEqualTo(latitude);
        assertThat(store.longitude()).isEqualTo(longitude);
        assertThat(store.logo()).isNull();
    }

    @Test
    @DisplayName("Should create store with pre-assigned ID")
    void should_create_store_with_pre_assigned_id() {
        // Given
        StoreId storeId = new StoreId(1L);
        String storeName = "Downtown Montreal Store";
        String webAddress = "https://montreal.store.com";
        String physicalAddress = "1234 Saint-Catherine St, Montreal, QC";
        BigDecimal latitude = new BigDecimal("45.5017");
        BigDecimal longitude = new BigDecimal("-73.5673");

        // When
        Store store = Store.create(
                storeId,
                storeName,
                webAddress,
                physicalAddress,
                latitude,
                longitude
        );

        // Then
        assertThat(store.id()).isEqualTo(storeId);
        assertThat(store.storeName()).isEqualTo(storeName);
        assertThat(store.webAddress()).isEqualTo(webAddress);
        assertThat(store.physicalAddress()).isEqualTo(physicalAddress);
    }

    @Test
    @DisplayName("Should reconstitute store successfully")
    void should_reconstitute_store() {
        // Given
        StoreId storeId = new StoreId(1L);
        String storeName = "Downtown Montreal Store";
        String webAddress = "https://montreal.store.com";
        String physicalAddress = "1234 Saint-Catherine St, Montreal, QC";
        BigDecimal latitude = new BigDecimal("45.5017");
        BigDecimal longitude = new BigDecimal("-73.5673");
        StoreLogo logo = new StoreLogo(
                new byte[]{1, 2, 3},
                "image/png",
                "logo.png",
                "UTF-8",
                LocalDate.now()
        );

        // When
        Store store = Store.reconstitute(
                storeId,
                storeName,
                webAddress,
                physicalAddress,
                latitude,
                longitude,
                logo
        );

        // Then
        assertThat(store.id()).isEqualTo(storeId);
        assertThat(store.storeName()).isEqualTo(storeName);
        assertThat(store.webAddress()).isEqualTo(webAddress);
        assertThat(store.physicalAddress()).isEqualTo(physicalAddress);
        assertThat(store.latitude()).isEqualTo(latitude);
        assertThat(store.longitude()).isEqualTo(longitude);
        assertThat(store.logo()).isEqualTo(logo);
    }

    @Test
    @DisplayName("Should throw StoreValidationException when reconstituting with null ID")
    void should_throw_exception_when_reconstituting_store_with_null_id() {
        // Given
        String storeName = "Downtown Montreal Store";
        String webAddress = "https://montreal.store.com";
        String physicalAddress = "1234 Saint-Catherine St, Montreal, QC";
        BigDecimal latitude = new BigDecimal("45.5017");
        BigDecimal longitude = new BigDecimal("-73.5673");

        // When & Then
        assertThatThrownBy(() -> Store.reconstitute(
                null,
                storeName,
                webAddress,
                physicalAddress,
                latitude,
                longitude,
                null
        ))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Store ID cannot be null when reconstituting");
    }
}

