package com.ecommerce.product.api;

import com.ecommerce.product.application.*;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductApplicationService productService;

    @PostMapping
    public ResponseEntity<ProductIdResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        CreateProductCommand command = new CreateProductCommand(
                request.name(),
                new Money(request.unitPrice()),
                request.detailsJson()
        );
        ProductId productId = productService.createProduct(command);
        URI location = URI.create("/api/products/" + productId.value());
        return ResponseEntity.created(location).body(new ProductIdResponse(productId.value()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDetailsResponse> getProduct(@PathVariable Long id) {
        ProductResponse response = productService.getProduct(new GetProductQuery(new ProductId(id)));
        return ResponseEntity.ok(ProductDetailsResponse.from(response));
    }

    @PatchMapping("/{id}/price")
    public ResponseEntity<Void> changePrice(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductPriceRequest request) {
        ChangeProductPriceCommand command = new ChangeProductPriceCommand(
                new ProductId(id),
                new Money(request.unitPrice())
        );
        productService.changeProductPrice(command);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/details")
    public ResponseEntity<Void> updateDetails(
            @PathVariable Long id,
            @RequestBody UpdateProductDetailsRequest request) {
        UpdateProductDetailsCommand command = new UpdateProductDetailsCommand(
                new ProductId(id),
                request.detailsJson()
        );
        productService.updateProductDetails(command);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> attachImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws IOException {
        AttachProductImageCommand command = new AttachProductImageCommand(
                new ProductId(id),
                file.getBytes(),
                file.getContentType(),
                file.getOriginalFilename(),
                StandardCharsets.UTF_8.name()
        );
        productService.attachProductImage(command);
        return ResponseEntity.noContent().build();
    }
}