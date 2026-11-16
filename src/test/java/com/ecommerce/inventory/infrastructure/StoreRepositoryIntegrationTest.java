package com.ecommerce.inventory.infrastructure;

import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;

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
}