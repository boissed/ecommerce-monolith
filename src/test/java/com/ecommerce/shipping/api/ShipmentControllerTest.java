package com.ecommerce.shipping.api;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.api.GlobalExceptionHandler;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.application.CreateShipmentCommand;
import com.ecommerce.shipping.application.ShipmentApplicationService;
import com.ecommerce.shipping.application.ShipmentResponse;
import com.ecommerce.shipping.domain.ShipmentId;
import com.ecommerce.shipping.domain.ShipmentStatus;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ShipmentController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("Shipment Controller - Slice Tests")
class ShipmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShipmentApplicationService shipmentApplicationService;

    @Nested
    @DisplayName("POST /api/shipments - Create Shipment")
    class CreateShipmentTests {

        @Test
        @DisplayName("API-1.1: should create shipment successfully and return 201 Created with Location header")
        void should_create_shipment() throws Exception {
            // Given
            Long shipmentId = 1L;
            Long storeId = 10L;
            Long customerId = 100L;
            String deliveryAddress = "123 Main St, Springfield, OR";

            ShipmentResponse response = new ShipmentResponse(
                    new ShipmentId(shipmentId),
                    new StoreId(storeId),
                    new CustomerId(customerId),
                    deliveryAddress,
                    ShipmentStatus.CREATED
            );

            when(shipmentApplicationService.createShipment(any(CreateShipmentCommand.class))).thenReturn(response);

            String requestJson = """
                    {
                        "storeId": 10,
                        "customerId": 100,
                        "deliveryAddress": "123 Main St, Springfield, OR"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/shipments")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", "/api/shipments/1"))
                    .andExpect(jsonPath("$.shipmentId.value").value(shipmentId))
                    .andExpect(jsonPath("$.storeId.value").value(storeId))
                    .andExpect(jsonPath("$.customerId.value").value(customerId))
                    .andExpect(jsonPath("$.deliveryAddress").value(deliveryAddress))
                    .andExpect(jsonPath("$.status").value("CREATED"));

            verify(shipmentApplicationService).createShipment(new CreateShipmentCommand(
                    new StoreId(storeId),
                    new CustomerId(customerId),
                    deliveryAddress
            ));
        }
    }
}