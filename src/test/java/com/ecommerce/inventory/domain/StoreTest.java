package com.ecommerce.inventory.domain;

import com.ecommerce.inventory.domain.exception.StoreValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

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

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    @DisplayName("Should throw StoreValidationException when store name is blank or null")
    void should_throw_exception_when_store_name_is_blank(String invalidName) {
        assertThatThrownBy(() -> Store.create(
                invalidName,
                "https://montreal.store.com",
                "1234 Saint-Catherine St",
                new BigDecimal("45.5017"),
                new BigDecimal("-73.5673")
        ))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Store name cannot be blank");
    }

    @Test
    @DisplayName("Should throw StoreValidationException when store name exceeds 255 characters")
    void should_throw_exception_when_store_name_exceeds_max_length() {
        String longName = "A".repeat(256);

        assertThatThrownBy(() -> Store.create(
                longName,
                "https://montreal.store.com",
                "1234 Saint-Catherine St",
                new BigDecimal("45.5017"),
                new BigDecimal("-73.5673")
        ))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Store name cannot exceed 255 characters");
    }

    @Test
    @DisplayName("Should create store with only web address")
    void should_create_store_with_only_web_address() {
        Store store = Store.create(
                "Online Store",
                "https://store.com",
                null,
                null,
                null
        );

        assertThat(store.webAddress()).isEqualTo("https://store.com");
        assertThat(store.physicalAddress()).isNull();
    }

    @Test
    @DisplayName("Should create store with only physical address")
    void should_create_store_with_only_physical_address() {
        Store store = Store.create(
                "Physical Store",
                null,
                "1234 Main St",
                null,
                null
        );

        assertThat(store.webAddress()).isNull();
        assertThat(store.physicalAddress()).isEqualTo("1234 Main St");
    }

    @Test
    @DisplayName("Should throw StoreValidationException when neither web address nor physical address is provided")
    void should_throw_exception_when_store_has_no_address() {
        assertThatThrownBy(() -> Store.create(
                "Downtown Store",
                null,
                null,
                new BigDecimal("45.5017"),
                new BigDecimal("-73.5673")
        ))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Store must have at least a web address or physical address");
    }

    @Test
    @DisplayName("Should throw StoreValidationException when web address exceeds 100 characters")
    void should_throw_exception_when_web_address_exceeds_max_length() {
        String longWebAddress = "https://" + "a".repeat(95) + ".com";

        assertThatThrownBy(() -> Store.create(
                "Downtown Store",
                longWebAddress,
                "1234 Saint-Catherine St",
                null,
                null
        ))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Web address cannot exceed 100 characters");
    }

    @Test
    @DisplayName("Should throw StoreValidationException when physical address exceeds 512 characters")
    void should_throw_exception_when_physical_address_exceeds_max_length() {
        String longPhysicalAddress = "A".repeat(513);

        assertThatThrownBy(() -> Store.create(
                "Downtown Store",
                "https://store.com",
                longPhysicalAddress,
                null,
                null
        ))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Physical address cannot exceed 512 characters");
    }

    @Test
    @DisplayName("Should throw StoreValidationException when only latitude is provided")
    void should_throw_exception_when_only_latitude_is_provided() {
        assertThatThrownBy(() -> Store.create(
                "Downtown Store",
                "https://store.com",
                "1234 Saint-Catherine St",
                new BigDecimal("45.5017"),
                null
        ))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Both latitude and longitude must be provided together");
    }

    @Test
    @DisplayName("Should throw StoreValidationException when only longitude is provided")
    void should_throw_exception_when_only_longitude_is_provided() {
        assertThatThrownBy(() -> Store.create(
                "Downtown Store",
                "https://store.com",
                "1234 Saint-Catherine St",
                null,
                new BigDecimal("-73.5673")
        ))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Both latitude and longitude must be provided together");
    }

    @ParameterizedTest
    @ValueSource(strings = {"-90.000001", "90.000001", "-100.0", "150.0"})
    @DisplayName("Should throw StoreValidationException when latitude is out of [-90, +90] range")
    void should_throw_exception_when_latitude_is_out_of_range(String invalidLat) {
        assertThatThrownBy(() -> Store.create(
                "Downtown Store",
                "https://store.com",
                "1234 Saint-Catherine St",
                new BigDecimal(invalidLat),
                new BigDecimal("-73.5673")
        ))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Latitude must be between -90.0 and +90.0");
    }

    @ParameterizedTest
    @ValueSource(strings = {"-180.000001", "180.000001", "-200.0", "200.0"})
    @DisplayName("Should throw StoreValidationException when longitude is out of [-180, +180] range")
    void should_throw_exception_when_longitude_is_out_of_range(String invalidLon) {
        assertThatThrownBy(() -> Store.create(
                "Downtown Store",
                "https://store.com",
                "1234 Saint-Catherine St",
                new BigDecimal("45.5017"),
                new BigDecimal(invalidLon)
        ))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Longitude must be between -180.0 and +180.0");
    }

    @Test
    @DisplayName("Should attach store logo successfully")
    void should_attach_store_logo() {
        // Given
        Store store = Store.create(
                "Downtown Store",
                "https://store.com",
                "1234 Saint-Catherine St",
                new BigDecimal("45.5017"),
                new BigDecimal("-73.5673")
        );
        StoreLogo logo = new StoreLogo(
                new byte[]{1, 2, 3},
                "image/png",
                "logo.png",
                "UTF-8",
                LocalDate.now()
        );

        // When
        store.attachLogo(logo);

        // Then
        assertThat(store.logo()).isEqualTo(logo);
    }

    @Test
    @DisplayName("Should throw StoreValidationException when attaching null logo")
    void should_throw_exception_when_attaching_null_logo() {
        // Given
        Store store = Store.create(
                "Downtown Store",
                "https://store.com",
                "1234 Saint-Catherine St",
                new BigDecimal("45.5017"),
                new BigDecimal("-73.5673")
        );

        // When & Then
        assertThatThrownBy(() -> store.attachLogo(null))
                .isInstanceOf(StoreValidationException.class)
                .hasMessage("Store logo cannot be null");
    }

    @Test
    @DisplayName("Should remove store logo successfully")
    void should_remove_store_logo() {
        // Given
        Store store = Store.create(
                "Downtown Store",
                "https://store.com",
                "1234 Saint-Catherine St",
                new BigDecimal("45.5017"),
                new BigDecimal("-73.5673")
        );
        StoreLogo logo = new StoreLogo(
                new byte[]{1, 2, 3},
                "image/png",
                "logo.png",
                "UTF-8",
                LocalDate.now()
        );
        store.attachLogo(logo);
        assertThat(store.logo()).isNotNull();

        // When
        store.removeLogo();

        // Then
        assertThat(store.logo()).isNull();
    }

    @Test
    @DisplayName("Should verify store equality based on StoreId")
    void should_verify_store_equality() {
        // Given
        StoreId id1 = new StoreId(1L);
        StoreId id2 = new StoreId(2L);

        Store store1 = Store.create(id1, "Store A", "https://a.com", null, null, null);
        Store store1SameId = Store.create(id1, "Store A Updated Name", "https://a-updated.com", null, null, null);
        Store store2 = Store.create(id2, "Store B", "https://b.com", null, null, null);

        // Then
        assertThat(store1).isEqualTo(store1SameId);
        assertThat(store1.hashCode()).isEqualTo(store1SameId.hashCode());
        assertThat(store1).isNotEqualTo(store2);
        assertThat(store1).isNotEqualTo(null);
        assertThat(store1).isNotEqualTo(new Object());
    }
}