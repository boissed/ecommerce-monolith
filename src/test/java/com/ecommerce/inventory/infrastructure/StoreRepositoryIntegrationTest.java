package com.ecommerce.inventory.infrastructure;

import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.StoreLogo;
import com.ecommerce.inventory.domain.StoreRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(StoreRepositoryImpl.class)
class StoreRepositoryIntegrationTest {

    @Autowired
    private StoreRepository storeRepository;

    @Test
    @DisplayName("should save store successfully and assign generated id")
    void should_save_store_successfully() {
        Store store = Store.create(
                "Downtown Flagship",
                "https://downtown.example.com",
                "123 Main St, Springfield",
                new BigDecimal("40.712800"),
                new BigDecimal("-74.006000")
        );

        Store savedStore = storeRepository.save(store);

        assertThat(savedStore).isNotNull();
        assertThat(savedStore.id()).isNotNull();
        assertThat(savedStore.id().value()).isPositive();
        assertThat(savedStore.storeName()).isEqualTo("Downtown Flagship");
        assertThat(savedStore.webAddress()).isEqualTo("https://downtown.example.com");
        assertThat(savedStore.physicalAddress()).isEqualTo("123 Main St, Springfield");
        assertThat(savedStore.latitude()).isEqualByComparingTo(new BigDecimal("40.712800"));
        assertThat(savedStore.longitude()).isEqualByComparingTo(new BigDecimal("-74.006000"));
    }

    @Test
    @DisplayName("should find store by id successfully")
    void should_find_store_by_id() {
        Store store = Store.create(
                "Uptown Branch",
                "https://uptown.example.com",
                "456 Elm St, Springfield",
                new BigDecimal("41.123400"),
                new BigDecimal("-73.987600")
        );
        Store savedStore = storeRepository.save(store);

        Optional<Store> foundStore = storeRepository.findById(savedStore.id());

        assertThat(foundStore).isPresent();
        assertThat(foundStore.get().id()).isEqualTo(savedStore.id());
        assertThat(foundStore.get().storeName()).isEqualTo("Uptown Branch");
        assertThat(foundStore.get().webAddress()).isEqualTo("https://uptown.example.com");
        assertThat(foundStore.get().physicalAddress()).isEqualTo("456 Elm St, Springfield");
        assertThat(foundStore.get().latitude()).isEqualByComparingTo(new BigDecimal("41.123400"));
        assertThat(foundStore.get().longitude()).isEqualByComparingTo(new BigDecimal("-73.987600"));
    }

    @Test
    @DisplayName("should return empty when store id is null")
    void should_return_empty_when_store_id_is_null() {
        Optional<Store> result = storeRepository.findById(null);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should return empty when store does not exist")
    void should_return_empty_when_store_does_not_exist() {
        Optional<Store> result = storeRepository.findById(new StoreId(999_999L));

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should find store by name successfully")
    void should_find_store_by_name() {
        Store store = Store.create(
                "Westside Outlet",
                "https://westside.example.com",
                "789 Oak Ave, Springfield",
                new BigDecimal("40.800000"),
                new BigDecimal("-74.100000")
        );
        storeRepository.save(store);

        Optional<Store> foundStore = storeRepository.findByName("Westside Outlet");

        assertThat(foundStore).isPresent();
        assertThat(foundStore.get().storeName()).isEqualTo("Westside Outlet");
        assertThat(foundStore.get().webAddress()).isEqualTo("https://westside.example.com");
        assertThat(foundStore.get().physicalAddress()).isEqualTo("789 Oak Ave, Springfield");
    }

    @Test
    @DisplayName("should return empty when store name is null")
    void should_return_empty_when_store_name_is_null() {
        Optional<Store> result = storeRepository.findByName(null);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should return empty when store name does not exist")
    void should_return_empty_when_store_name_does_not_exist() {
        Optional<Store> result = storeRepository.findByName("NonExistentStore");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should list all stores successfully")
    void should_list_all_stores() {
        Store store1 = Store.create(
                "North Store",
                "https://north.example.com",
                "100 North Rd, Springfield",
                new BigDecimal("42.000000"),
                new BigDecimal("-73.000000")
        );
        Store store2 = Store.create(
                "South Store",
                "https://south.example.com",
                "200 South Rd, Springfield",
                new BigDecimal("40.000000"),
                new BigDecimal("-75.000000")
        );
        storeRepository.save(store1);
        storeRepository.save(store2);

        List<Store> allStores = storeRepository.findAll();

        assertThat(allStores).hasSizeGreaterThanOrEqualTo(2);
        assertThat(allStores).extracting(Store::storeName)
                .contains("North Store", "South Store");
    }

    @Test
    @DisplayName("should check store exists by name correctly")
    void should_check_store_exists_by_name() {
        Store store = Store.create(
                "Eastside Mall",
                "https://eastside.example.com",
                "300 East Mall Way, Springfield",
                new BigDecimal("40.750000"),
                new BigDecimal("-73.950000")
        );
        storeRepository.save(store);

        assertThat(storeRepository.existsByName("Eastside Mall")).isTrue();
        assertThat(storeRepository.existsByName("NonExistentStore")).isFalse();
    }

    @Test
    @DisplayName("should return false when checking existence with null name")
    void should_return_false_when_checking_existence_with_null_name() {
        assertThat(storeRepository.existsByName(null)).isFalse();
    }

    @Test
    @DisplayName("should persist and retrieve store with logo successfully")
    void should_persist_and_retrieve_store_with_logo() {
        Store store = Store.create(
                "Branded Store",
                "https://branded.example.com",
                "500 Brand Blvd, Springfield",
                new BigDecimal("40.700000"),
                new BigDecimal("-74.050000")
        );
        byte[] logoBytes = new byte[]{0x12, 0x34, 0x56, 0x78};
        StoreLogo logo = new StoreLogo(
                logoBytes,
                "image/png",
                "store-logo.png",
                "UTF-8",
                LocalDate.of(2025, 1, 15)
        );
        store.attachLogo(logo);

        Store savedStore = storeRepository.save(store);
        Optional<Store> foundStore = storeRepository.findById(savedStore.id());

        assertThat(foundStore).isPresent();
        assertThat(foundStore.get().logo()).isNotNull();
        assertThat(foundStore.get().logo().content()).isEqualTo(logoBytes);
        assertThat(foundStore.get().logo().mimeType()).isEqualTo("image/png");
        assertThat(foundStore.get().logo().filename()).isEqualTo("store-logo.png");
        assertThat(foundStore.get().logo().charset()).isEqualTo("UTF-8");
        assertThat(foundStore.get().logo().lastUpdated()).isEqualTo(LocalDate.of(2025, 1, 15));
    }

    @Test
    @DisplayName("should update and remove store logo successfully")
    void should_update_and_remove_store_logo() {
        Store store = Store.create(
                "Logo Update Store",
                "https://logoupdate.example.com",
                "600 Brand Blvd, Springfield",
                new BigDecimal("40.700000"),
                new BigDecimal("-74.050000")
        );
        StoreLogo initialLogo = new StoreLogo(
                new byte[]{0x01, 0x02},
                "image/jpeg",
                "initial.jpg",
                "UTF-8",
                LocalDate.of(2025, 1, 1)
        );
        store.attachLogo(initialLogo);
        Store savedStore = storeRepository.save(store);

        savedStore.removeLogo();
        Store updatedStore = storeRepository.save(savedStore);

        Optional<Store> foundStore = storeRepository.findById(updatedStore.id());
        assertThat(foundStore).isPresent();
        assertThat(foundStore.get().logo()).isNull();
    }
}