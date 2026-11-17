package com.ecommerce.inventory.infrastructure;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.InventoryRepository;
import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreRepository;
import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.product.infrastructure.ProductRepositoryImpl;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({StoreRepositoryImpl.class, ProductRepositoryImpl.class, InventoryRepositoryImpl.class})
class InventoryRepositoryIntegrationTest {

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Test
    @DisplayName("should save inventory successfully and assign generated id")
    void should_save_inventory_successfully() {
        Store store = storeRepository.save(Store.create(
                "Warehouse Hub",
                "https://warehouse.example.com",
                "100 Logistics Blvd",
                new BigDecimal("40.000000"),
                new BigDecimal("-74.000000")
        ));

        Product product = productRepository.save(Product.create(
                "Mechanical Keyboard",
                new Money(new BigDecimal("129.99"))
        ));

        Inventory inventory = Inventory.create(store.id(), product.id(), 50);

        Inventory savedInventory = inventoryRepository.save(inventory);

        assertThat(savedInventory).isNotNull();
        assertThat(savedInventory.id()).isNotNull();
        assertThat(savedInventory.id().value()).isPositive();
        assertThat(savedInventory.storeId()).isEqualTo(store.id());
        assertThat(savedInventory.productId()).isEqualTo(product.id());
        assertThat(savedInventory.productInventory()).isEqualTo(50);
    }

    @Test
    @DisplayName("should find inventory by id successfully")
    void should_find_inventory_by_id() {
        Store store = storeRepository.save(Store.create(
                "Central Store",
                "https://central.example.com",
                "200 Central Ave",
                new BigDecimal("40.500000"),
                new BigDecimal("-74.200000")
        ));

        Product product = productRepository.save(Product.create(
                "Wireless Mouse",
                new Money(new BigDecimal("49.99"))
        ));

        Inventory savedInventory = inventoryRepository.save(Inventory.create(store.id(), product.id(), 75));

        Optional<Inventory> foundInventory = inventoryRepository.findById(savedInventory.id());

        assertThat(foundInventory).isPresent();
        assertThat(foundInventory.get().id()).isEqualTo(savedInventory.id());
        assertThat(foundInventory.get().storeId()).isEqualTo(store.id());
        assertThat(foundInventory.get().productId()).isEqualTo(product.id());
        assertThat(foundInventory.get().productInventory()).isEqualTo(75);
    }

    @Test
    @DisplayName("should return empty when inventory id is null")
    void should_return_empty_when_inventory_id_is_null() {
        Optional<Inventory> result = inventoryRepository.findById(null);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should return empty when inventory does not exist")
    void should_return_empty_when_inventory_does_not_exist() {
        Optional<Inventory> result = inventoryRepository.findById(new InventoryId(999_999L));

        assertThat(result).isEmpty();
    }
}