package com.ecommerce;

import com.ecommerce.customer.domain.CustomerRepository;
import com.ecommerce.product.domain.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class EcommerceMonolithApplicationTests {

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private CustomerRepository customerRepository;

    @Test
    void contextLoads() {
    }
}