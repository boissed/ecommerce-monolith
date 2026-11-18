package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.CreateStoreCommand;
import com.ecommerce.inventory.application.StoreAlreadyExistsException;
import com.ecommerce.inventory.application.StoreApplicationService;
import com.ecommerce.inventory.domain.StoreId;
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

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StoreController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("Store Controller - Slice Tests")
class StoreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StoreApplicationService storeService;

    @Nested
    @DisplayName("POST /api/stores - Create Store")
    class CreateStoreTests {

        @Test
        @DisplayName("API-1.1: should return 201 Created with id and Location header when store request is valid")
        void should_create_store_successfully() throws Exception {
            // Given
            Long generatedId = 1L;
            when(storeService.createStore(any(CreateStoreCommand.class)))
                    .thenReturn(new StoreId(generatedId));

            String requestBody = """
                    {
                        "storeName": "Main Flagship Store",
                        "webAddress": "https://store.example.com",
                        "physicalAddress": "123 Commerce St, Seattle, WA",
                        "latitude": 47.6062,
                        "longitude": -122.3321
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/stores")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", "/api/stores/" + generatedId))
                    .andExpect(jsonPath("$.id").value(generatedId));

            verify(storeService).createStore(new CreateStoreCommand(
                    "Main Flagship Store",
                    "https://store.example.com",
                    "123 Commerce St, Seattle, WA",
                    new BigDecimal("47.6062"),
                    new BigDecimal("-122.3321")
            ));
        }

        @Test
        @DisplayName("API-1.1: should return 400 Bad Request when store name is blank")
        void should_return_400_when_store_payload_is_invalid() throws Exception {
            // Given
            String requestBody = """
                    {
                        "storeName": "",
                        "webAddress": "https://store.example.com"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/stores")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Bad Request"))
                    .andExpect(jsonPath("$.errors.storeName").value("Store name cannot be blank"));

            verify(storeService, never()).createStore(any());
        }

        @Test
        @DisplayName("API-1.1: should return 409 Conflict when store name already exists")
        void should_return_409_when_store_name_already_exists() throws Exception {
            // Given
            String storeName = "Duplicate Store";
            when(storeService.createStore(any(CreateStoreCommand.class)))
                    .thenThrow(new StoreAlreadyExistsException(String.format("Store with name '%s' already exists", storeName)));

            String requestBody = """
                    {
                        "storeName": "Duplicate Store",
                        "webAddress": "https://duplicate.example.com"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/stores")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.title").value("Conflict"))
                    .andExpect(jsonPath("$.detail").value(String.format("Store with name '%s' already exists", storeName)));
        }
    }
}
