package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.CheckStockAvailabilityQuery;
import com.ecommerce.inventory.application.GetInventoryByIdQuery;
import com.ecommerce.inventory.application.GetInventoryQuery;
import com.ecommerce.inventory.application.InitializeInventoryCommand;
import com.ecommerce.inventory.application.InventoryAlreadyExistsException;
import com.ecommerce.inventory.application.InventoryApplicationService;
import com.ecommerce.inventory.application.InventoryNotFoundException;
import com.ecommerce.inventory.application.InventoryResponse;
import com.ecommerce.inventory.application.ReduceStockCommand;
import com.ecommerce.inventory.application.ReplenishStockCommand;
import com.ecommerce.inventory.application.StockOperationResponse;
import com.ecommerce.inventory.application.StoreNotFoundException;
import com.ecommerce.inventory.domain.InventoryId;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.inventory.domain.exception.InsufficientStockException;
import com.ecommerce.shared.api.GlobalExceptionHandler;
import com.ecommerce.shared.domain.ProductId;
import com.ecommerce.shared.domain.Quantity;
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
            when(inventoryService.getInventoryById(new GetInventoryByIdQuery(new InventoryId(nonExistentId))))
                    .thenThrow(new InventoryNotFoundException(String.format("Inventory not found with id: %d", nonExistentId)));

            // When & Then
            mockMvc.perform(get("/api/inventory/{id}", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Inventory not found with id: %d", nonExistentId)));

            verify(inventoryService).getInventoryById(new GetInventoryByIdQuery(new InventoryId(nonExistentId)));
        }
    }

    @Nested
    @DisplayName("GET /api/inventory - Query Inventory")
    class QueryInventoryTests {

        @Test
        @DisplayName("API-2.3: should return 200 OK with single inventory record when querying by storeId and productId")
        void should_get_inventory_by_store_and_product() throws Exception {
            // Given
            Long storeId = 1L;
            Long productId = 100L;
            InventoryResponse inventoryResponse = new InventoryResponse(
                    new InventoryId(10L),
                    new StoreId(storeId),
                    new ProductId(productId),
                    45
            );

            when(inventoryService.getInventory(new GetInventoryQuery(new StoreId(storeId), new ProductId(productId))))
                    .thenReturn(inventoryResponse);

            // When & Then
            mockMvc.perform(get("/api/inventory")
                            .param("storeId", storeId.toString())
                            .param("productId", productId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(10L))
                    .andExpect(jsonPath("$.storeId").value(storeId))
                    .andExpect(jsonPath("$.productId").value(productId))
                    .andExpect(jsonPath("$.productInventory").value(45));

            verify(inventoryService).getInventory(new GetInventoryQuery(new StoreId(storeId), new ProductId(productId)));
        }

        @Test
        @DisplayName("API-2.3: should return 200 OK with list of inventory records when querying by storeId only")
        void should_list_inventory_by_store() throws Exception {
            // Given
            Long storeId = 1L;
            InventoryResponse inv1 = new InventoryResponse(new InventoryId(10L), new StoreId(storeId), new ProductId(101L), 30);
            InventoryResponse inv2 = new InventoryResponse(new InventoryId(11L), new StoreId(storeId), new ProductId(102L), 15);

            when(inventoryService.getInventoryByStore(new StoreId(storeId)))
                    .thenReturn(List.of(inv1, inv2));

            // When & Then
            mockMvc.perform(get("/api/inventory")
                            .param("storeId", storeId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(10L))
                    .andExpect(jsonPath("$[0].productId").value(101L))
                    .andExpect(jsonPath("$[0].productInventory").value(30))
                    .andExpect(jsonPath("$[1].id").value(11L))
                    .andExpect(jsonPath("$[1].productId").value(102L))
                    .andExpect(jsonPath("$[1].productInventory").value(15));

            verify(inventoryService).getInventoryByStore(new StoreId(storeId));
        }

        @Test
        @DisplayName("API-2.3: should return 200 OK with list of inventory records when querying by productId only")
        void should_list_inventory_by_product() throws Exception {
            // Given
            Long productId = 100L;
            InventoryResponse inv1 = new InventoryResponse(new InventoryId(10L), new StoreId(1L), new ProductId(productId), 40);
            InventoryResponse inv2 = new InventoryResponse(new InventoryId(12L), new StoreId(2L), new ProductId(productId), 25);

            when(inventoryService.getInventoryByProduct(new ProductId(productId)))
                    .thenReturn(List.of(inv1, inv2));

            // When & Then
            mockMvc.perform(get("/api/inventory")
                            .param("productId", productId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(10L))
                    .andExpect(jsonPath("$[0].storeId").value(1L))
                    .andExpect(jsonPath("$[0].productInventory").value(40))
                    .andExpect(jsonPath("$[1].id").value(12L))
                    .andExpect(jsonPath("$[1].storeId").value(2L))
                    .andExpect(jsonPath("$[1].productInventory").value(25));

            verify(inventoryService).getInventoryByProduct(new ProductId(productId));
        }

        @Test
        @DisplayName("API-2.3: should return 404 Not Found when inventory not found by store and product")
        void should_return_404_when_store_and_product_inventory_not_found() throws Exception {
            // Given
            Long storeId = 1L;
            Long productId = 999L;
            when(inventoryService.getInventory(new GetInventoryQuery(new StoreId(storeId), new ProductId(productId))))
                    .thenThrow(new InventoryNotFoundException(new StoreId(storeId), new ProductId(productId)));

            // When & Then
            mockMvc.perform(get("/api/inventory")
                            .param("storeId", storeId.toString())
                            .param("productId", productId.toString()))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Inventory not found for store %d and product %d", storeId, productId)));

            verify(inventoryService).getInventory(new GetInventoryQuery(new StoreId(storeId), new ProductId(productId)));
        }
    }

    @Nested
    @DisplayName("POST /api/inventory/replenish - Replenish Stock")
    class ReplenishStockTests {

        @Test
        @DisplayName("API-2.4: should return 200 OK and updated stock info when replenish request is valid")
        void should_replenish_stock_successfully() throws Exception {
            // Given
            Long storeId = 1L;
            Long productId = 100L;
            StockOperationResponse operationResponse = new StockOperationResponse(
                    new StoreId(storeId),
                    new ProductId(productId),
                    new Quantity(25),
                    75
            );

            when(inventoryService.replenishStock(any(ReplenishStockCommand.class)))
                    .thenReturn(operationResponse);

            String requestBody = """
                    {
                        "storeId": 1,
                        "productId": 100,
                        "quantity": 25
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory/replenish")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.storeId").value(storeId))
                    .andExpect(jsonPath("$.productId").value(productId))
                    .andExpect(jsonPath("$.quantity").value(25))
                    .andExpect(jsonPath("$.availableStock").value(75));

            verify(inventoryService).replenishStock(new ReplenishStockCommand(
                    new StoreId(storeId),
                    new ProductId(productId),
                    new Quantity(25)
            ));
        }

        @Test
        @DisplayName("API-2.4: should return 400 Bad Request when replenish payload is invalid")
        void should_return_400_when_replenish_payload_is_invalid() throws Exception {
            // Given
            String requestBody = """
                    {
                        "storeId": null,
                        "productId": null,
                        "quantity": 0
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory/replenish")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.storeId").value("Store ID cannot be null"))
                    .andExpect(jsonPath("$.errors.productId").value("Product ID cannot be null"))
                    .andExpect(jsonPath("$.errors.quantity").value("Quantity must be positive"));

            verify(inventoryService, never()).replenishStock(any());
        }

        @Test
        @DisplayName("API-2.4: should return 404 Not Found when replenishing non-existent inventory")
        void should_return_404_when_replenishing_non_existent_inventory() throws Exception {
            // Given
            Long storeId = 1L;
            Long productId = 999L;
            when(inventoryService.replenishStock(any(ReplenishStockCommand.class)))
                    .thenThrow(new InventoryNotFoundException(new StoreId(storeId), new ProductId(productId)));

            String requestBody = """
                    {
                        "storeId": 1,
                        "productId": 999,
                        "quantity": 25
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory/replenish")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Inventory not found for store %d and product %d", storeId, productId)));
        }
    }

    @Nested
    @DisplayName("POST /api/inventory/reduce - Reduce Stock")
    class ReduceStockTests {

        @Test
        @DisplayName("API-2.5: should return 200 OK and updated stock info when reduce request is valid")
        void should_reduce_stock_successfully() throws Exception {
            // Given
            Long storeId = 1L;
            Long productId = 100L;
            StockOperationResponse operationResponse = new StockOperationResponse(
                    new StoreId(storeId),
                    new ProductId(productId),
                    new Quantity(5),
                    70
            );

            when(inventoryService.reduceStock(any(ReduceStockCommand.class)))
                    .thenReturn(operationResponse);

            String requestBody = """
                    {
                        "storeId": 1,
                        "productId": 100,
                        "quantity": 5
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory/reduce")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.storeId").value(storeId))
                    .andExpect(jsonPath("$.productId").value(productId))
                    .andExpect(jsonPath("$.quantity").value(5))
                    .andExpect(jsonPath("$.availableStock").value(70));

            verify(inventoryService).reduceStock(new ReduceStockCommand(
                    new StoreId(storeId),
                    new ProductId(productId),
                    new Quantity(5)
            ));
        }

        @Test
        @DisplayName("API-2.5: should return 400 Bad Request when reduce payload is invalid")
        void should_return_400_when_reduce_payload_is_invalid() throws Exception {
            // Given
            String requestBody = """
                    {
                        "storeId": null,
                        "productId": null,
                        "quantity": -1
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory/reduce")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.storeId").value("Store ID cannot be null"))
                    .andExpect(jsonPath("$.errors.productId").value("Product ID cannot be null"))
                    .andExpect(jsonPath("$.errors.quantity").value("Quantity must be positive"));

            verify(inventoryService, never()).reduceStock(any());
        }

        @Test
        @DisplayName("API-2.5: should return 404 Not Found when reducing non-existent inventory")
        void should_return_404_when_reducing_non_existent_inventory() throws Exception {
            // Given
            Long storeId = 1L;
            Long productId = 999L;
            when(inventoryService.reduceStock(any(ReduceStockCommand.class)))
                    .thenThrow(new InventoryNotFoundException(new StoreId(storeId), new ProductId(productId)));

            String requestBody = """
                    {
                        "storeId": 1,
                        "productId": 999,
                        "quantity": 5
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory/reduce")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Inventory not found for store %d and product %d", storeId, productId)));
        }

        @Test
        @DisplayName("API-2.5: should return 409 Conflict when reducing insufficient stock")
        void should_return_409_when_reducing_insufficient_stock() throws Exception {
            // Given
            when(inventoryService.reduceStock(any(ReduceStockCommand.class)))
                    .thenThrow(new InsufficientStockException("Insufficient stock: available 2, requested 5"));

            String requestBody = """
                    {
                        "storeId": 1,
                        "productId": 100,
                        "quantity": 5
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/inventory/reduce")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Conflict"))
                    .andExpect(jsonPath("$.detail").value("Insufficient stock: available 2, requested 5"));
        }
    }

    @Nested
    @DisplayName("GET /api/inventory/availability - Check Stock Availability")
    class CheckStockAvailabilityTests {

        @Test
        @DisplayName("API-2.6: should return 200 OK and availability response when stock is available")
        void should_check_stock_availability_successfully() throws Exception {
            // Given
            Long storeId = 1L;
            Long productId = 100L;
            int quantity = 10;

            when(inventoryService.isStockAvailable(new CheckStockAvailabilityQuery(
                    new StoreId(storeId),
                    new ProductId(productId),
                    new Quantity(quantity)
            ))).thenReturn(true);

            // When & Then
            mockMvc.perform(get("/api/inventory/availability")
                            .param("storeId", storeId.toString())
                            .param("productId", productId.toString())
                            .param("quantity", String.valueOf(quantity)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.storeId").value(storeId))
                    .andExpect(jsonPath("$.productId").value(productId))
                    .andExpect(jsonPath("$.quantity").value(quantity))
                    .andExpect(jsonPath("$.available").value(true));

            verify(inventoryService).isStockAvailable(new CheckStockAvailabilityQuery(
                    new StoreId(storeId),
                    new ProductId(productId),
                    new Quantity(quantity)
            ));
        }

        @Test
        @DisplayName("API-2.6: should return 404 Not Found when checking availability for non-existent inventory")
        void should_return_404_when_checking_availability_for_non_existent_inventory() throws Exception {
            // Given
            Long storeId = 1L;
            Long productId = 999L;
            int quantity = 10;

            when(inventoryService.isStockAvailable(new CheckStockAvailabilityQuery(
                    new StoreId(storeId),
                    new ProductId(productId),
                    new Quantity(quantity)
            ))).thenThrow(new InventoryNotFoundException(new StoreId(storeId), new ProductId(productId)));

            // When & Then
            mockMvc.perform(get("/api/inventory/availability")
                            .param("storeId", storeId.toString())
                            .param("productId", productId.toString())
                            .param("quantity", String.valueOf(quantity)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Inventory not found for store %d and product %d", storeId, productId)));
        }
    }
}