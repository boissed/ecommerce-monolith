package com.ecommerce.order.api;

import com.ecommerce.order.application.OrderService;
import com.ecommerce.order.application.PlaceOrderCommand;
import com.ecommerce.order.domain.OrderId;
import com.ecommerce.shared.api.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Nested
    @DisplayName("POST /api/orders - Place Order")
    class PlaceOrderTests {

        @Test
        @DisplayName("should return 201 Created with orderId and Location header when request is valid")
        void should_return_201_when_place_order_is_valid() throws Exception {
            // Given
            String generatedOrderId = "1001";
            when(orderService.placeOrder(any(PlaceOrderCommand.class)))
                    .thenReturn(new OrderId(generatedOrderId));

            String requestBody = """
                    {
                        "customerId": 100,
                        "items": [
                            {
                                "productId": 10,
                                "quantity": 2
                            }
                        ]
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/orders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", "/api/orders/" + generatedOrderId))
                    .andExpect(jsonPath("$.orderId").value(generatedOrderId));
        }
    }


    @Test
    @DisplayName("should return 400 Bad Request when customerId is missing")
    void should_return_400_when_customer_id_is_missing() throws Exception {
        // Given: Payload missing customerId
        String invalidRequestBody = """
                    {
                        "items": [
                            {
                                "productId": 10,
                                "quantity": 2
                            }
                        ]
                    }
                    """;

        // When & Then
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.errors.customerId").exists());

        verify(orderService, never()).placeOrder(any());
    }


    @Test
    @DisplayName("should return 400 Bad Request when items list is empty")
    void should_return_400_when_items_list_is_empty() throws Exception {
        // Given: Payload with empty items
        String invalidRequestBody = """
                    {
                        "customerId": 100,
                        "items": []
                    }
                    """;

        // When & Then
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.errors.items").exists());

        verify(orderService, never()).placeOrder(any());
    }

    @Test
    @DisplayName("should return 400 Bad Request when item quantity is less than 1")
    void should_return_400_when_quantity_is_invalid() throws Exception {
        // Given: Payload with quantity 0
        String invalidRequestBody = """
                    {
                        "customerId": 100,
                        "items": [
                            {
                                "productId": 10,
                                "quantity": 0
                            }
                        ]
                    }
                    """;

        // When & Then
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.errors['items[0].quantity']").exists());

        verify(orderService, never()).placeOrder(any());
    }
}