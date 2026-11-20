package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.CreateStoreCommand;
import com.ecommerce.inventory.application.GetStoreLogoQuery;
import com.ecommerce.inventory.application.GetStoreQuery;
import com.ecommerce.inventory.application.RemoveStoreLogoCommand;
import com.ecommerce.inventory.application.StoreAlreadyExistsException;
import com.ecommerce.inventory.application.StoreApplicationService;
import com.ecommerce.inventory.application.StoreLogoNotFoundException;
import com.ecommerce.inventory.application.StoreLogoResponse;
import com.ecommerce.inventory.application.StoreNotFoundException;
import com.ecommerce.inventory.application.StoreResponse;
import com.ecommerce.inventory.application.UpdateStoreLogoCommand;
import com.ecommerce.inventory.domain.StoreId;
import com.ecommerce.shared.api.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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

    @Nested
    @DisplayName("GET /api/stores/{id} - Get Store by ID")
    class GetStoreByIdTests {

        @Test
        @DisplayName("API-1.2: should return 200 OK and store details when store exists")
        void should_get_store_by_id_successfully() throws Exception {
            // Given
            Long storeId = 1L;
            StoreResponse storeResponse = new StoreResponse(
                    new StoreId(storeId),
                    "Main Flagship Store",
                    "https://store.example.com",
                    "123 Commerce St, Seattle, WA",
                    new BigDecimal("47.6062"),
                    new BigDecimal("-122.3321"),
                    false,
                    null,
                    null
            );

            when(storeService.getStore(new GetStoreQuery(new StoreId(storeId))))
                    .thenReturn(storeResponse);

            // When & Then
            mockMvc.perform(get("/api/stores/{id}", storeId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(storeId))
                    .andExpect(jsonPath("$.storeName").value("Main Flagship Store"))
                    .andExpect(jsonPath("$.webAddress").value("https://store.example.com"))
                    .andExpect(jsonPath("$.physicalAddress").value("123 Commerce St, Seattle, WA"))
                    .andExpect(jsonPath("$.latitude").value(47.6062))
                    .andExpect(jsonPath("$.longitude").value(-122.3321))
                    .andExpect(jsonPath("$.hasLogo").value(false))
                    .andExpect(jsonPath("$.logoFilename").doesNotExist())
                    .andExpect(jsonPath("$.logoMimeType").doesNotExist());

            verify(storeService).getStore(new GetStoreQuery(new StoreId(storeId)));
        }

        @Test
        @DisplayName("API-1.2: should return 404 Not Found when store does not exist")
        void should_return_404_when_store_not_found_by_id() throws Exception {
            // Given
            Long nonExistentId = 999L;
            when(storeService.getStore(new GetStoreQuery(new StoreId(nonExistentId))))
                    .thenThrow(new StoreNotFoundException(new StoreId(nonExistentId)));

            // When & Then
            mockMvc.perform(get("/api/stores/{id}", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Store not found with id: %d", nonExistentId)));

            verify(storeService).getStore(new GetStoreQuery(new StoreId(nonExistentId)));
        }
    }

    @Nested
    @DisplayName("GET /api/stores?name={name} - Get Store by Name")
    class GetStoreByNameTests {

        @Test
        @DisplayName("API-1.3: should return 200 OK and store details when store exists by name")
        void should_get_store_by_name_successfully() throws Exception {
            // Given
            String storeName = "Main Flagship Store";
            StoreResponse storeResponse = new StoreResponse(
                    new StoreId(1L),
                    storeName,
                    "https://store.example.com",
                    "123 Commerce St, Seattle, WA",
                    new BigDecimal("47.6062"),
                    new BigDecimal("-122.3321"),
                    false,
                    null,
                    null
            );

            when(storeService.getStoreByName(storeName)).thenReturn(storeResponse);

            // When & Then
            mockMvc.perform(get("/api/stores")
                            .param("name", storeName))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.storeName").value(storeName))
                    .andExpect(jsonPath("$.webAddress").value("https://store.example.com"))
                    .andExpect(jsonPath("$.physicalAddress").value("123 Commerce St, Seattle, WA"))
                    .andExpect(jsonPath("$.latitude").value(47.6062))
                    .andExpect(jsonPath("$.longitude").value(-122.3321))
                    .andExpect(jsonPath("$.hasLogo").value(false));

            verify(storeService).getStoreByName(storeName);
        }

        @Test
        @DisplayName("API-1.3: should return 404 Not Found when store not found by name")
        void should_return_404_when_store_not_found_by_name() throws Exception {
            // Given
            String nonExistentName = "Non Existent Store";
            when(storeService.getStoreByName(nonExistentName))
                    .thenThrow(new StoreNotFoundException(String.format("Store not found with name: %s", nonExistentName)));

            // When & Then
            mockMvc.perform(get("/api/stores")
                            .param("name", nonExistentName))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Store not found with name: %s", nonExistentName)));

            verify(storeService).getStoreByName(nonExistentName);
        }
    }

    @Nested
    @DisplayName("GET /api/stores - List All Stores")
    class GetAllStoresTests {

        @Test
        @DisplayName("API-1.4: should return 200 OK and list of all stores")
        void should_list_all_stores_successfully() throws Exception {
            // Given
            StoreResponse store1 = new StoreResponse(
                    new StoreId(1L),
                    "Main Flagship Store",
                    "https://store1.example.com",
                    "123 Commerce St, Seattle, WA",
                    new BigDecimal("47.6062"),
                    new BigDecimal("-122.3321"),
                    false,
                    null,
                    null
            );

            StoreResponse store2 = new StoreResponse(
                    new StoreId(2L),
                    "Downtown Branch",
                    "https://store2.example.com",
                    "456 Market St, Seattle, WA",
                    new BigDecimal("47.6080"),
                    new BigDecimal("-122.3350"),
                    true,
                    "branch-logo.png",
                    "image/png"
            );

            when(storeService.getAllStores()).thenReturn(List.of(store1, store2));

            // When & Then
            mockMvc.perform(get("/api/stores"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(1L))
                    .andExpect(jsonPath("$[0].storeName").value("Main Flagship Store"))
                    .andExpect(jsonPath("$[0].hasLogo").value(false))
                    .andExpect(jsonPath("$[1].id").value(2L))
                    .andExpect(jsonPath("$[1].storeName").value("Downtown Branch"))
                    .andExpect(jsonPath("$[1].hasLogo").value(true))
                    .andExpect(jsonPath("$[1].logoFilename").value("branch-logo.png"))
                    .andExpect(jsonPath("$[1].logoMimeType").value("image/png"));

            verify(storeService).getAllStores();
        }
    }

    @Nested
    @DisplayName("PUT /api/stores/{id}/logo - Upload Store Logo")
    class UploadStoreLogoTests {

        @Test
        @DisplayName("API-1.5: should return 204 No Content when logo is uploaded successfully")
        void should_upload_store_logo_successfully() throws Exception {
            // Given
            Long storeId = 1L;
            byte[] fileBytes = "sample-image-data".getBytes();
            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "logo.png",
                    "image/png",
                    fileBytes
            );

            // When & Then
            mockMvc.perform(multipart(HttpMethod.PUT, "/api/stores/{id}/logo", storeId)
                            .file(file))
                    .andExpect(status().isNoContent());

            ArgumentCaptor<UpdateStoreLogoCommand> commandCaptor = ArgumentCaptor.forClass(UpdateStoreLogoCommand.class);
            verify(storeService).updateStoreLogo(commandCaptor.capture());

            UpdateStoreLogoCommand capturedCommand = commandCaptor.getValue();
            assertThat(capturedCommand.storeId()).isEqualTo(new StoreId(storeId));
            assertThat(capturedCommand.content()).isEqualTo(fileBytes);
            assertThat(capturedCommand.mimeType()).isEqualTo("image/png");
            assertThat(capturedCommand.filename()).isEqualTo("logo.png");
            assertThat(capturedCommand.charset()).isNull();
        }

        @Test
        @DisplayName("API-1.5: should return 404 Not Found when uploading logo for non-existent store")
        void should_return_404_when_uploading_logo_for_non_existent_store() throws Exception {
            // Given
            Long nonExistentId = 999L;
            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "logo.png",
                    "image/png",
                    "sample-image-data".getBytes()
            );

            doThrow(new StoreNotFoundException(new StoreId(nonExistentId)))
                    .when(storeService).updateStoreLogo(any(UpdateStoreLogoCommand.class));

            // When & Then
            mockMvc.perform(multipart(HttpMethod.PUT, "/api/stores/{id}/logo", nonExistentId)
                            .file(file))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Store not found with id: %d", nonExistentId)));
        }
    }

    @Nested
    @DisplayName("GET /api/stores/{id}/logo - Download Store Logo")
    class DownloadStoreLogoTests {

        @Test
        @DisplayName("API-1.6: should return 200 OK with binary content and headers when store has logo")
        void should_download_store_logo_successfully() throws Exception {
            // Given
            Long storeId = 1L;
            byte[] logoBytes = "image-binary-content".getBytes();
            StoreLogoResponse logoResponse = new StoreLogoResponse(
                    logoBytes,
                    "image/png",
                    "logo.png"
            );

            when(storeService.getStoreLogo(new GetStoreLogoQuery(new StoreId(storeId))))
                    .thenReturn(logoResponse);

            // When & Then
            mockMvc.perform(get("/api/stores/{id}/logo", storeId))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png"))
                    .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"logo.png\""))
                    .andExpect(content().bytes(logoBytes));

            verify(storeService).getStoreLogo(new GetStoreLogoQuery(new StoreId(storeId)));
        }

        @Test
        @DisplayName("API-1.6: should return 404 Not Found when store does not exist")
        void should_return_404_when_downloading_logo_from_non_existent_store() throws Exception {
            // Given
            Long nonExistentId = 999L;
            when(storeService.getStoreLogo(new GetStoreLogoQuery(new StoreId(nonExistentId))))
                    .thenThrow(new StoreNotFoundException(new StoreId(nonExistentId)));

            // When & Then
            mockMvc.perform(get("/api/stores/{id}/logo", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Store not found with id: %d", nonExistentId)));

            verify(storeService).getStoreLogo(new GetStoreLogoQuery(new StoreId(nonExistentId)));
        }

        @Test
        @DisplayName("API-1.6: should return 404 Not Found when store has no logo")
        void should_return_404_when_store_has_no_logo() throws Exception {
            // Given
            Long storeId = 1L;
            when(storeService.getStoreLogo(new GetStoreLogoQuery(new StoreId(storeId))))
                    .thenThrow(new StoreLogoNotFoundException(new StoreId(storeId)));

            // When & Then
            mockMvc.perform(get("/api/stores/{id}/logo", storeId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Store logo not found for store id: %d", storeId)));

            verify(storeService).getStoreLogo(new GetStoreLogoQuery(new StoreId(storeId)));
        }
    }

    @Nested
    @DisplayName("DELETE /api/stores/{id}/logo - Remove Store Logo")
    class RemoveStoreLogoTests {

        @Test
        @DisplayName("API-1.7: should return 204 No Content when store logo is removed successfully")
        void should_remove_store_logo_successfully() throws Exception {
            // Given
            Long storeId = 1L;

            // When & Then
            mockMvc.perform(delete("/api/stores/{id}/logo", storeId))
                    .andExpect(status().isNoContent());

            verify(storeService).removeStoreLogo(new RemoveStoreLogoCommand(new StoreId(storeId)));
        }

        @Test
        @DisplayName("API-1.7: should return 404 Not Found when removing logo for non-existent store")
        void should_return_404_when_removing_logo_for_non_existent_store() throws Exception {
            // Given
            Long nonExistentId = 999L;
            doThrow(new StoreNotFoundException(new StoreId(nonExistentId)))
                    .when(storeService).removeStoreLogo(new RemoveStoreLogoCommand(new StoreId(nonExistentId)));

            // When & Then
            mockMvc.perform(delete("/api/stores/{id}/logo", nonExistentId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value("Not Found"))
                    .andExpect(jsonPath("$.detail").value(String.format("Store not found with id: %d", nonExistentId)));

            verify(storeService).removeStoreLogo(new RemoveStoreLogoCommand(new StoreId(nonExistentId)));
        }
    }
}