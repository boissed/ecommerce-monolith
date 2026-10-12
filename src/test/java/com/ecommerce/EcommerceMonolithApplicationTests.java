package com.ecommerce;

import com.ecommerce.product.application.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class EcommerceMonolithApplicationTests {

    @MockitoBean
    private ProductService productService;

    @Test
    void contextLoads() {
    }
}