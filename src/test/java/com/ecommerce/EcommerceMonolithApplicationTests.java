package com.ecommerce;

import com.ecommerce.customer.domain.CustomerRepository;
import com.ecommerce.inventory.domain.InventoryRepository;
import com.ecommerce.inventory.domain.StoreRepository;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.shipping.domain.ShipmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class EcommerceMonolithApplicationTests {

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private CustomerRepository customerRepository;

    @MockitoBean
    private StoreRepository storeRepository;

    @MockitoBean
    private InventoryRepository inventoryRepository;

    @MockitoBean
    private ShipmentRepository shipmentRepository;

    @Test
    void contextLoads() {
    }
}