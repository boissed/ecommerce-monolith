package com.ecommerce.product.api;

import com.ecommerce.product.application.CreateProductCommand;
import com.ecommerce.product.application.GetProductQuery;
import com.ecommerce.product.application.ProductApplicationService;
import com.ecommerce.product.application.ProductResponse;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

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
}