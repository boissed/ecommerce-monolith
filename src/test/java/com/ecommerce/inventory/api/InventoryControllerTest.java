package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.GetInventoryByIdQuery;
import com.ecommerce.inventory.application.InitializeInventoryCommand;
import com.ecommerce.inventory.application.InventoryAlreadyExistsException;
import com.ecommerce.inventory.application.InventoryApplicationService;
import com.ecommerce.inventory.application.InventoryNotFoundException;
import com.ecommerce.inventory.application.InventoryResponse;
import com.ecommerce.inventory.application.StoreNotFoundException;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.api.GlobalExceptionHandler;
import com.ecommerce.shared.domain.ProductId;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("Inventory Controller - Slice Tests")
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventoryApplicationService inventoryService;

    @Nested
    @DisplayName("POST /api/inventory - Initialize Inventory")
    class InitializeInventoryTests {

        @Test
        @DisplayName("API-2.1: should return 201 Created with id and Location header when initialization request is valid")
        void should_initialize_inventory_successfully() throws Exception {
            // Given
            Long generatedInventoryId = 10L;
            when(inventoryService.initializeInventory(any(InitializeInventoryCommand.class)))
                    .thenReturn(new InventoryId(generatedInventoryId));

            String requestBody = """
                    {
                        "storeId": 1,
                        "productId": 100,
                        "initialStock": 50
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", "/api/inventory/" + generatedInventoryId))
                    .andExpect(jsonPath("$.id").value(generatedInventoryId));

            verify(inventoryService).initializeInventory(new InitializeInventoryCommand(
                    new StoreId(1L),
                    new ProductId(100L),
                    50
            ));
        }

        @Test
        @DisplayName("API-2.1: should return 400 Bad Request when storeId is null, productId is null, or initialStock is negative")
        void should_return_400_when_inventory_payload_is_invalid() throws Exception {
            // Given
            String requestBody = """
                    {
                        "storeId": null,
                        "productId": null,
                        "initialStock": -5
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.storeId").value("Store ID cannot be null"))
                    .andExpect(jsonPath("$.errors.productId").value("Product ID cannot be null"))
                    .andExpect(jsonPath("$.errors.initialStock").value("Initial stock cannot be negative"));

            verify(inventoryService, never()).initializeInventory(any());
        }

        @Test
        @DisplayName("API-2.1: should return 404 Not Found when store does not exist for initialization")
        void should_return_404_when_store_not_found_for_initialization() throws Exception {
            // Given
            Long nonExistentStoreId = 999L;
            when(inventoryService.initializeInventory(any(InitializeInventoryCommand.class)))
                    .thenThrow(new StoreNotFoundException(new StoreId(nonExistentStoreId)));

            String requestBody = """
                    {
                        "storeId": 999,
                        "productId": 100,
                        "initialStock": 50
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Store not found with id: %d", nonExistentStoreId)));
        }

        @Test
        @DisplayName("API-2.1: should return 409 Conflict when inventory already exists for store and product")
        void should_return_409_when_inventory_already_exists() throws Exception {
            // Given
            StoreId storeId = new StoreId(1L);
            ProductId productId = new ProductId(100L);
            when(inventoryService.initializeInventory(any(InitializeInventoryCommand.class)))
                    .thenThrow(new InventoryAlreadyExistsException(storeId, productId));

            String requestBody = """
                    {
                        "storeId": 1,
                        "productId": 100,
                        "initialStock": 50
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Conflict"))
                    .andExpect(jsonPath("$.detail").value(String.format("Inventory already exists for store %d and product %d", storeId.value(), productId.value())));
        }
    }

    @Nested
    @DisplayName("GET /api/inventory/{id} - Get Inventory by ID")
    class GetInventoryByIdTests {

        @Test
        @DisplayName("API-2.2: should return 200 OK and inventory details when inventory exists")
        void should_get_inventory_by_id_successfully() throws Exception {
            // Given
            Long inventoryId = 10L;
            InventoryResponse inventoryResponse = new InventoryResponse(
                    new InventoryId(inventoryId),
                    new StoreId(1L),
                    new ProductId(100L),
                    50
            );

            when(inventoryService.getInventoryById(new GetInventoryByIdQuery(new InventoryId(inventoryId))))
                    .thenReturn(inventoryResponse);

            // When & Then
            mockMvc.perform(get("/api/inventory/{id}", inventoryId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(inventoryId))
                    .andExpect(jsonPath("$.storeId").value(1L))
                    .andExpect(jsonPath("$.productId").value(100L))
                    .andExpect(jsonPath("$.productInventory").value(50));

            verify(inventoryService).getInventoryById(new GetInventoryByIdQuery(new InventoryId(inventoryId)));
        }

        @Test
        @DisplayName("API-2.2: should return 404 Not Found when inventory does not exist")
        void should_return_404_when_inventory_not_found_by_id() throws Exception {
            // Given
            Long nonExistentId = 999L;
            when(inventoryService.getInventoryById(new GetInventoryByIdQuery
                    (new InventoryId(nonExistentId))))
                    .thenThrow(new InventoryNotFoundException(
                            String.format("Inventory not found with id: %d", nonExistentId)));

            // When & Then
            mockMvc.perform(get("/api/inventory/{id}", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Inventory not found with id: %d", nonExistentId)));

            verify(inventoryService).getInventoryById(new GetInventoryByIdQuery(new InventoryId(nonExistentId)));
        }
    }
}