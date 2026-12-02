package com.ecommerce.shipping.api;

import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.api.GlobalExceptionHandler;
import com.ecommerce.shared.domain.CustomerId;
import com.ecommerce.shipping.application.CreateShipmentCommand;
import com.ecommerce.shipping.application.DeliverShipmentCommand;
import com.ecommerce.shipping.application.GetShipmentQuery;
import com.ecommerce.shipping.application.ShipPackageCommand;
import com.ecommerce.shipping.application.ShipmentApplicationService;
import com.ecommerce.shipping.application.ShipmentResponse;
import com.ecommerce.shipping.application.TrackShipmentInTransitCommand;
import com.ecommerce.shipping.domain.ShipmentId;
import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.domain.exception.IllegalShipmentStateException;
import com.ecommerce.shipping.domain.exception.ShipmentNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

        @Test
        @DisplayName("API-1.1: should return 400 Bad Request when create shipment request is invalid")
        void should_return_bad_request_when_create_shipment_request_invalid() throws Exception {
            // Given
            String invalidRequestJson = """
                    {
                        "storeId": null,
                        "customerId": null,
                        "deliveryAddress": ""
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/shipments")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequestJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.storeId").value("Store ID is required"))
                    .andExpect(jsonPath("$.errors.customerId").value("Customer ID is required"))
                    .andExpect(jsonPath("$.errors.deliveryAddress").value("Delivery address is required"));

            verify(shipmentApplicationService, never()).createShipment(any());
        }
    }

    @Nested
    @DisplayName("PUT /api/shipments/{id}/ship - Mark Shipment as Shipped")
    class ShipPackageTests {

        @Test
        @DisplayName("API-1.2: should mark shipment as shipped and return 200 OK")
        void should_mark_shipment_as_shipped() throws Exception {
            // Given
            Long shipmentId = 1L;
            ShipmentResponse response = new ShipmentResponse(
                    new ShipmentId(shipmentId),
                    new StoreId(10L),
                    new CustomerId(100L),
                    "123 Main St, Springfield, OR",
                    ShipmentStatus.SHIPPED
            );

            when(shipmentApplicationService.shipPackage(new ShipPackageCommand(new ShipmentId(shipmentId))))
                    .thenReturn(response);

            // When & Then
            mockMvc.perform(put("/api/shipments/{id}/ship", shipmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.shipmentId.value").value(shipmentId))
                    .andExpect(jsonPath("$.status").value("SHIPPED"));

            verify(shipmentApplicationService).shipPackage(new ShipPackageCommand(new ShipmentId(shipmentId)));
        }

        @Test
        @DisplayName("API-1.2: should return 404 Not Found when shipping non-existent shipment")
        void should_return_not_found_when_shipping_non_existent_shipment() throws Exception {
            // Given
            Long nonExistentId = 999L;
            when(shipmentApplicationService.shipPackage(new ShipPackageCommand(new ShipmentId(nonExistentId))))
                    .thenThrow(new ShipmentNotFoundException(new ShipmentId(nonExistentId)));

            // When & Then
            mockMvc.perform(put("/api/shipments/{id}/ship", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Shipment not found with id: %d", nonExistentId)));

            verify(shipmentApplicationService).shipPackage(new ShipPackageCommand(new ShipmentId(nonExistentId)));
        }

        @Test
        @DisplayName("API-1.2: should return 409 Conflict when shipping from invalid state")
        void should_return_conflict_when_shipping_from_invalid_state() throws Exception {
            // Given
            Long shipmentId = 1L;
            when(shipmentApplicationService.shipPackage(new ShipPackageCommand(new ShipmentId(shipmentId))))
                    .thenThrow(new IllegalShipmentStateException("Cannot ship shipment in status: DELIVERED"));

            // When & Then
            mockMvc.perform(put("/api/shipments/{id}/ship", shipmentId))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Conflict"))
                    .andExpect(jsonPath("$.detail").value("Cannot ship shipment in status: DELIVERED"));

            verify(shipmentApplicationService).shipPackage(new ShipPackageCommand(new ShipmentId(shipmentId)));
        }
    }

    @Nested
    @DisplayName("PUT /api/shipments/{id}/in-transit - Mark Shipment as In-Transit")
    class TrackShipmentInTransitTests {

        @Test
        @DisplayName("API-1.3: should mark shipment as in-transit and return 200 OK")
        void should_mark_shipment_as_in_transit() throws Exception {
            // Given
            Long shipmentId = 1L;
            ShipmentResponse response = new ShipmentResponse(
                    new ShipmentId(shipmentId),
                    new StoreId(10L),
                    new CustomerId(100L),
                    "123 Main St, Springfield, OR",
                    ShipmentStatus.IN_TRANSIT
            );

            when(shipmentApplicationService.trackShipmentInTransit(new TrackShipmentInTransitCommand(new ShipmentId(shipmentId))))
                    .thenReturn(response);

            // When & Then
            mockMvc.perform(put("/api/shipments/{id}/in-transit", shipmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.shipmentId.value").value(shipmentId))
                    .andExpect(jsonPath("$.status").value("IN_TRANSIT"));

            verify(shipmentApplicationService).trackShipmentInTransit(new TrackShipmentInTransitCommand(new ShipmentId(shipmentId)));
        }

        @Test
        @DisplayName("API-1.3: should return 404 Not Found when tracking in-transit for non-existent shipment")
        void should_return_not_found_when_tracking_in_transit_for_non_existent_shipment() throws Exception {
            // Given
            Long nonExistentId = 999L;
            when(shipmentApplicationService.trackShipmentInTransit(new TrackShipmentInTransitCommand(new ShipmentId(nonExistentId))))
                    .thenThrow(new ShipmentNotFoundException(new ShipmentId(nonExistentId)));

            // When & Then
            mockMvc.perform(put("/api/shipments/{id}/in-transit", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Shipment not found with id: %d", nonExistentId)));

            verify(shipmentApplicationService).trackShipmentInTransit(new TrackShipmentInTransitCommand(new ShipmentId(nonExistentId)));
        }

        @Test
        @DisplayName("API-1.3: should return 409 Conflict when tracking in-transit from invalid state")
        void should_return_conflict_when_tracking_in_transit_from_invalid_state() throws Exception {
            // Given
            Long shipmentId = 1L;
            when(shipmentApplicationService.trackShipmentInTransit(new TrackShipmentInTransitCommand(new ShipmentId(shipmentId))))
                    .thenThrow(new IllegalShipmentStateException("Cannot set in-transit for shipment in status: CREATED"));

            // When & Then
            mockMvc.perform(put("/api/shipments/{id}/in-transit", shipmentId))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Conflict"))
                    .andExpect(jsonPath("$.detail").value("Cannot set in-transit for shipment in status: CREATED"));

            verify(shipmentApplicationService).trackShipmentInTransit(new TrackShipmentInTransitCommand(new ShipmentId(shipmentId)));
        }
    }

    @Nested
    @DisplayName("PUT /api/shipments/{id}/deliver - Mark Shipment as Delivered")
    class DeliverShipmentTests {

        @Test
        @DisplayName("API-1.4: should mark shipment as delivered and return 200 OK")
        void should_mark_shipment_as_delivered() throws Exception {
            // Given
            Long shipmentId = 1L;
            ShipmentResponse response = new ShipmentResponse(
                    new ShipmentId(shipmentId),
                    new StoreId(10L),
                    new CustomerId(100L),
                    "123 Main St, Springfield, OR",
                    ShipmentStatus.DELIVERED
            );

            when(shipmentApplicationService.deliverShipment(new DeliverShipmentCommand(new ShipmentId(shipmentId))))
                    .thenReturn(response);

            // When & Then
            mockMvc.perform(put("/api/shipments/{id}/deliver", shipmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.shipmentId.value").value(shipmentId))
                    .andExpect(jsonPath("$.status").value("DELIVERED"));

            verify(shipmentApplicationService).deliverShipment(new DeliverShipmentCommand(new ShipmentId(shipmentId)));
        }

        @Test
        @DisplayName("API-1.4: should return 404 Not Found when delivering non-existent shipment")
        void should_return_not_found_when_delivering_non_existent_shipment() throws Exception {
            // Given
            Long nonExistentId = 999L;
            when(shipmentApplicationService.deliverShipment(new DeliverShipmentCommand(new ShipmentId(nonExistentId))))
                    .thenThrow(new ShipmentNotFoundException(new ShipmentId(nonExistentId)));

            // When & Then
            mockMvc.perform(put("/api/shipments/{id}/deliver", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Shipment not found with id: %d", nonExistentId)));

            verify(shipmentApplicationService).deliverShipment(new DeliverShipmentCommand(new ShipmentId(nonExistentId)));
        }

        @Test
        @DisplayName("API-1.4: should return 409 Conflict when delivering from invalid state")
        void should_return_conflict_when_delivering_from_invalid_state() throws Exception {
            // Given
            Long shipmentId = 1L;
            when(shipmentApplicationService.deliverShipment(new DeliverShipmentCommand(new ShipmentId(shipmentId))))
                    .thenThrow(new IllegalShipmentStateException("Cannot deliver shipment in status: SHIPPED"));

            // When & Then
            mockMvc.perform(put("/api/shipments/{id}/deliver", shipmentId))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Conflict"))
                    .andExpect(jsonPath("$.detail").value("Cannot deliver shipment in status: SHIPPED"));

            verify(shipmentApplicationService).deliverShipment(new DeliverShipmentCommand(new ShipmentId(shipmentId)));
        }
    }

    @Nested
    @DisplayName("GET /api/shipments/{id} - Get Shipment by ID")
    class GetShipmentByIdTests {

        @Test
        @DisplayName("API-2.1: should return 200 OK and shipment details when shipment exists")
        void should_get_shipment_by_id() throws Exception {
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

            when(shipmentApplicationService.getShipmentById(new GetShipmentQuery(new ShipmentId(shipmentId))))
                    .thenReturn(response);

            // When & Then
            mockMvc.perform(get("/api/shipments/{id}", shipmentId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.shipmentId.value").value(shipmentId))
                    .andExpect(jsonPath("$.storeId.value").value(storeId))
                    .andExpect(jsonPath("$.customerId.value").value(customerId))
                    .andExpect(jsonPath("$.deliveryAddress").value(deliveryAddress))
                    .andExpect(jsonPath("$.status").value("CREATED"));

            verify(shipmentApplicationService).getShipmentById(new GetShipmentQuery(new ShipmentId(shipmentId)));
        }

        @Test
        @DisplayName("API-2.1: should return 404 Not Found when shipment not found by id")
        void should_return_not_found_when_shipment_not_found_by_id() throws Exception {
            // Given
            Long nonExistentId = 999L;
            when(shipmentApplicationService.getShipmentById(new GetShipmentQuery(new ShipmentId(nonExistentId))))
                    .thenThrow(new ShipmentNotFoundException(new ShipmentId(nonExistentId)));

            // When & Then
            mockMvc.perform(get("/api/shipments/{id}", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Shipment not found with id: %d", nonExistentId)));

            verify(shipmentApplicationService).getShipmentById(new GetShipmentQuery(new ShipmentId(nonExistentId)));
        }
    }

    @Nested
    @DisplayName("GET /api/shipments - Query Shipments")
    class QueryShipmentsTests {

        @Test
        @DisplayName("API-2.2: should return 200 OK with shipments matching storeId")
        void should_list_shipments_by_store_id() throws Exception {
            // Given
            Long storeId = 10L;
            ShipmentResponse s1 = new ShipmentResponse(
                    new ShipmentId(1L),
                    new StoreId(storeId),
                    new CustomerId(100L),
                    "123 Main St, Springfield, OR",
                    ShipmentStatus.CREATED
            );
            ShipmentResponse s2 = new ShipmentResponse(
                    new ShipmentId(2L),
                    new StoreId(storeId),
                    new CustomerId(101L),
                    "456 Oak St, Springfield, OR",
                    ShipmentStatus.SHIPPED
            );

            when(shipmentApplicationService.getShipmentsByStore(new StoreId(storeId)))
                    .thenReturn(List.of(s1, s2));

            // When & Then
            mockMvc.perform(get("/api/shipments")
                            .param("storeId", storeId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].shipmentId.value").value(1L))
                    .andExpect(jsonPath("$[0].storeId.value").value(storeId))
                    .andExpect(jsonPath("$[1].shipmentId.value").value(2L))
                    .andExpect(jsonPath("$[1].storeId.value").value(storeId));

            verify(shipmentApplicationService).getShipmentsByStore(new StoreId(storeId));
        }

        @Test
        @DisplayName("API-2.3: should return 200 OK with shipments matching customerId")
        void should_list_shipments_by_customer_id() throws Exception {
            // Given
            Long customerId = 100L;
            ShipmentResponse s1 = new ShipmentResponse(
                    new ShipmentId(1L),
                    new StoreId(10L),
                    new CustomerId(customerId),
                    "123 Main St, Springfield, OR",
                    ShipmentStatus.CREATED
            );
            ShipmentResponse s2 = new ShipmentResponse(
                    new ShipmentId(3L),
                    new StoreId(20L),
                    new CustomerId(customerId),
                    "123 Main St, Springfield, OR",
                    ShipmentStatus.DELIVERED
            );

            when(shipmentApplicationService.getShipmentsByCustomer(new CustomerId(customerId)))
                    .thenReturn(List.of(s1, s2));

            // When & Then
            mockMvc.perform(get("/api/shipments")
                            .param("customerId", customerId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].shipmentId.value").value(1L))
                    .andExpect(jsonPath("$[0].customerId.value").value(customerId))
                    .andExpect(jsonPath("$[1].shipmentId.value").value(3L))
                    .andExpect(jsonPath("$[1].customerId.value").value(customerId));

            verify(shipmentApplicationService).getShipmentsByCustomer(new CustomerId(customerId));
        }

        @Test
        @DisplayName("API-2.4: should return 200 OK with shipments matching status")
        void should_list_shipments_by_status() throws Exception {
            // Given
            ShipmentResponse s1 = new ShipmentResponse(
                    new ShipmentId(1L),
                    new StoreId(10L),
                    new CustomerId(100L),
                    "123 Main St, Springfield, OR",
                    ShipmentStatus.SHIPPED
            );
            ShipmentResponse s2 = new ShipmentResponse(
                    new ShipmentId(2L),
                    new StoreId(20L),
                    new CustomerId(101L),
                    "456 Oak St, Springfield, OR",
                    ShipmentStatus.SHIPPED
            );

            when(shipmentApplicationService.getShipmentsByStatus(ShipmentStatus.SHIPPED))
                    .thenReturn(List.of(s1, s2));

            // When & Then
            mockMvc.perform(get("/api/shipments")
                            .param("status", "SHIPPED"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].shipmentId.value").value(1L))
                    .andExpect(jsonPath("$[0].status").value("SHIPPED"))
                    .andExpect(jsonPath("$[1].shipmentId.value").value(2L))
                    .andExpect(jsonPath("$[1].status").value("SHIPPED"));

            verify(shipmentApplicationService).getShipmentsByStatus(ShipmentStatus.SHIPPED);
        }
    }
}