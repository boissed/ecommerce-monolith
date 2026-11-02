package com.ecommerce.inventory.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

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
}