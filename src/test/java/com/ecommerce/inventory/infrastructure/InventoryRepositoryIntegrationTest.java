package com.ecommerce.inventory.infrastructure;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.domain.InventoryRepository;
import com.ecommerce.inventory.domain.Store;
import com.ecommerce.inventory.domain.StoreRepository;
import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.product.infrastructure.ProductRepositoryImpl;
import com.ecommerce.shared.domain.Money;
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
}