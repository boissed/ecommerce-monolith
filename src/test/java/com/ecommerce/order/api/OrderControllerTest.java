package com.ecommerce.order.api;

import com.ecommerce.order.application.*;
import com.ecommerce.order.domain.OrderId;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.domain.exception.OrderAccessDeniedException;
import com.ecommerce.order.domain.exception.OrderNotFoundException;
import com.ecommerce.order.domain.exception.OrderStateException;
import com.ecommerce.shared.api.GlobalExceptionHandler;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

    @Nested
    @DisplayName("GET /api/orders/{orderId} - Get Order Details")
    class GetOrderDetailsTests {

        @Test
        @DisplayName("should return 200 OK with order details when order exists and customer matches")
        void should_return_200_and_order_details_when_order_exists() throws Exception {
            // Given
            String orderId = "1001";
            Long customerId = 100L;

            List<OrderItemDTO> items = List.of(
                    new OrderItemDTO(
                            new ProductId(10L),
                            "Wireless Mouse",
                            new Money(new BigDecimal("99.99")),
                            new Quantity(2),
                            new Money(new BigDecimal("199.98"))
                    )
            );

            OrderDTO orderDTO = new OrderDTO(
                    new OrderId(orderId),
                    new CustomerId(customerId),
                    OrderStatus.PENDING,
                    new Money(new BigDecimal("199.98")),
                    items
            );

            when(orderService.getOrderDetails(new GetOrderQuery(new OrderId(orderId),
                    new CustomerId(customerId)))).thenReturn(orderDTO);

            // When & Then
            mockMvc.perform(get("/api/orders/{orderId}", orderId)
                            .header("X-Customer-Id", customerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.orderId").value(orderId))
                    .andExpect(jsonPath("$.customerId").value(customerId))
                    .andExpect(jsonPath("$.status").value("PENDING"))
                    .andExpect(jsonPath("$.totalAmount").value(199.98))
                    .andExpect(jsonPath("$.items").isArray())
                    .andExpect(jsonPath("$.items[0].productId").value(10))
                    .andExpect(jsonPath("$.items[0].productName").value("Wireless Mouse"))
                    .andExpect(jsonPath("$.items[0].unitPrice").value(99.99))
                    .andExpect(jsonPath("$.items[0].quantity").value(2))
                    .andExpect(jsonPath("$.items[0].subtotal").value(199.98));
        }

        @Test
        @DisplayName("should return 404 Not Found when order does not exist")
        void should_return_404_when_order_not_found() throws Exception {
            // Given
            String nonExistentOrderId = "9999";
            Long customerId = 100L;

            when(orderService.getOrderDetails(new GetOrderQuery(new OrderId(nonExistentOrderId),
                    new CustomerId(customerId))))
                    .thenThrow(new OrderNotFoundException(new OrderId(nonExistentOrderId)));

            // When & Then
            mockMvc.perform(get("/api/orders/{orderId}", nonExistentOrderId)
                            .header("X-Customer-Id", customerId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value("Order not found with ID: " + nonExistentOrderId));
        }

        @Test
        @DisplayName("should return 403 Forbidden when customer does not own the order")
        void should_return_403_when_customer_access_denied() throws Exception {
            // Given
            String orderId = "1001";
            Long unauthorizedCustomerId = 200L;

            when(orderService.getOrderDetails(new GetOrderQuery(new OrderId(orderId),
                    new CustomerId(unauthorizedCustomerId))))
                    .thenThrow(new OrderAccessDeniedException(new CustomerId(unauthorizedCustomerId),
                            new OrderId(orderId)));

            // When & Then
            mockMvc.perform(get("/api/orders/{orderId}", orderId)
                            .header("X-Customer-Id", unauthorizedCustomerId))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.title").value("Forbidden"))
                    .andExpect(jsonPath("$.detail").value("Customer " + unauthorizedCustomerId + " does not have permission to modify order " + orderId));
        }
    }

    @Nested
    @DisplayName("POST /api/orders/{orderId}/cancel - Cancel Order")
    class CancelOrderTests {

        @Test
        @DisplayName("API-6: should return 204 No Content when cancelling pending order")
        void should_return_204_when_cancelling_order() throws Exception {
            // Given
            String orderId = "1001";
            Long customerId = 100L;
            String requestBody = """
                    {
                        "reason": "Changed my mind"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/orders/{orderId}/cancel", orderId)
                            .header("X-Customer-Id", customerId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNoContent());

            verify(orderService).cancelOrder(new CancelOrderCommand(
                    new OrderId(orderId),
                    new CustomerId(customerId),
                    "Changed my mind"
            ));
        }

        @Test
        @DisplayName("API-7: should return 409 Conflict when attempting to cancel confirmed order")
        void should_return_409_when_cancelling_confirmed_order() throws Exception {
            // Given
            String orderId = "1001";
            Long customerId = 100L;
            CancelOrderCommand command = new CancelOrderCommand(
                    new OrderId(orderId),
                    new CustomerId(customerId),
                    "Changed my mind"
            );

            org.mockito.Mockito.doThrow(new OrderStateException("Cannot cancel confirmed order"))
                    .when(orderService).cancelOrder(command);

            String requestBody = """
                    {
                        "reason": "Changed my mind"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/orders/{orderId}/cancel", orderId)
                            .header("X-Customer-Id", customerId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Conflict"))
                    .andExpect(jsonPath("$.detail").value("Cannot cancel confirmed order"));
        }
    }

    @Nested
    @DisplayName("POST /api/orders/{orderId}/confirm - Confirm Order")
    class ConfirmOrderTests {

        @Test
        @DisplayName("API-8: should return 204 No Content when confirming order successfully")
        void should_return_204_when_confirming_order() throws Exception {
            // Given
            String orderId = "1001";

            // When & Then
            mockMvc.perform(post("/api/orders/{orderId}/confirm", orderId))
                    .andExpect(status().isNoContent());

            verify(orderService).confirmOrder(new ConfirmOrderCommand(new OrderId(orderId)));
        }
    }


    @Nested
    @DisplayName("GET /api/orders - List Customer Orders")
    class ListCustomerOrdersTests {

        @Test
        @DisplayName("API-9: should return 200 OK with paginated list of customer orders")
        void should_return_200_paginated_customer_orders() throws Exception {
            // Given
            Long customerId = 100L;
            Pageable pageable = PageRequest.of(0, 10);

            OrderSummaryDTO summary1 = new OrderSummaryDTO(
                    new OrderId("1001"),
                    OrderStatus.PENDING,
                    new Money(new BigDecimal("199.98")),
                    2
            );
            OrderSummaryDTO summary2 = new OrderSummaryDTO(
                    new OrderId("1002"),
                    OrderStatus.CONFIRMED,
                    new Money(new BigDecimal("50.00")),
                    1
            );

            Page<OrderSummaryDTO> pageResult = new PageImpl<>(List.of(summary1, summary2), pageable, 2);

            when(orderService.listCustomerOrders(new ListCustomerOrdersQuery(
                    new CustomerId(customerId),
                    null,
                    pageable
            ))).thenReturn(pageResult);

            // When & Then
            mockMvc.perform(get("/api/orders")
                            .param("customerId", customerId.toString())
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.content[0].orderId").value("1001"))
                    .andExpect(jsonPath("$.content[0].status").value("PENDING"))
                    .andExpect(jsonPath("$.content[0].totalAmount").value(199.98))
                    .andExpect(jsonPath("$.content[0].itemCount").value(2))
                    .andExpect(jsonPath("$.content[1].orderId").value("1002"))
                    .andExpect(jsonPath("$.content[1].status").value("CONFIRMED"))
                    .andExpect(jsonPath("$.content[1].totalAmount").value(50.00))
                    .andExpect(jsonPath("$.content[1].itemCount").value(1))
                    .andExpect(jsonPath("$.totalElements").value(2));
        }

        @Test
        @DisplayName("API-9: should filter customer orders by status when status parameter is present")
        void should_filter_customer_orders_by_status() throws Exception {
            // Given
            Long customerId = 100L;
            Pageable pageable = PageRequest.of(0, 10);

            OrderSummaryDTO summary = new OrderSummaryDTO(
                    new OrderId("1002"),
                    OrderStatus.CONFIRMED,
                    new Money(new BigDecimal("50.00")),
                    1
            );

            Page<OrderSummaryDTO> pageResult = new PageImpl<>(List.of(summary), pageable, 1);

            when(orderService.listCustomerOrders(new ListCustomerOrdersQuery(
                    new CustomerId(customerId),
                    OrderStatus.CONFIRMED,
                    pageable
            ))).thenReturn(pageResult);

            // When & Then
            mockMvc.perform(get("/api/orders")
                            .param("customerId", customerId.toString())
                            .param("status", "CONFIRMED")
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].orderId").value("1002"))
                    .andExpect(jsonPath("$.content[0].status").value("CONFIRMED"))
                    .andExpect(jsonPath("$.totalElements").value(1));
        }
    }
}
