package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.CreateStoreCommand;
import com.ecommerce.inventory.application.GetStoreLogoQuery;
import com.ecommerce.inventory.application.GetStoreQuery;
import com.ecommerce.inventory.application.RemoveStoreLogoCommand;
import com.ecommerce.inventory.application.StoreApplicationService;
import com.ecommerce.inventory.application.StoreLogoResponse;
import com.ecommerce.inventory.application.StoreResponse;
import com.ecommerce.inventory.application.UpdateStoreLogoCommand;
import com.ecommerce.inventory.domain.StoreId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreApplicationService storeService;

    @PostMapping
    public ResponseEntity<CreateStoreResponseDto> createStore(
            @Valid @RequestBody CreateStoreRequest request
    ) {
        StoreId storeId = storeService.createStore(new CreateStoreCommand(
                request.storeName(),
                request.webAddress(),
                request.physicalAddress(),
                request.latitude(),
                request.longitude()
        ));

        URI location = URI.create("/api/stores/" + storeId.value());
        return ResponseEntity.created(location)
                .body(new CreateStoreResponseDto(storeId.value()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StoreResponseDto> getStoreById(@PathVariable Long id) {
        StoreResponse storeResponse = storeService.getStore(new GetStoreQuery(new StoreId(id)));
        return ResponseEntity.ok(StoreResponseDto.from(storeResponse));
    }

    @GetMapping(params = "name")
    public ResponseEntity<StoreResponseDto> getStoreByName(@RequestParam String name) {
        StoreResponse storeResponse = storeService.getStoreByName(name);
        return ResponseEntity.ok(StoreResponseDto.from(storeResponse));
    }

    @GetMapping
    public ResponseEntity<List<StoreResponseDto>> getAllStores() {
        List<StoreResponseDto> stores = storeService.getAllStores().stream()
                .map(StoreResponseDto::from)
                .toList();
        return ResponseEntity.ok(stores);
    }

    @PutMapping("/{id}/logo")
    public ResponseEntity<Void> uploadLogo(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        storeService.updateStoreLogo(new UpdateStoreLogoCommand(
                new StoreId(id),
                file.getBytes(),
                file.getContentType(),
                file.getOriginalFilename(),
                null
        ));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/logo")
    public ResponseEntity<byte[]> downloadLogo(@PathVariable Long id) {
        StoreLogoResponse logo = storeService.getStoreLogo(new GetStoreLogoQuery(new StoreId(id)));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(logo.mimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + logo.filename() + "\"")
                .body(logo.content());
    }

    @DeleteMapping("/{id}/logo")
    public ResponseEntity<Void> removeLogo(@PathVariable Long id) {
        storeService.removeStoreLogo(new RemoveStoreLogoCommand(new StoreId(id)));
        return ResponseEntity.noContent().build();
    }
}