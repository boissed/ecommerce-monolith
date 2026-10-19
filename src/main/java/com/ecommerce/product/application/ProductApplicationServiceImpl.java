package com.ecommerce.product.application;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductDetails;
import com.ecommerce.product.domain.ProductImage;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductApplicationServiceImpl implements ProductApplicationService {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public ProductId createProduct(CreateProductCommand command) {
        Product product = Product.create(command.name(), command.unitPrice());

        if (command.detailsJson() != null && !command.detailsJson().isBlank()) {
            product.updateDetails(ProductDetails.of(command.detailsJson()));
        }

        Product savedProduct = productRepository.save(product);
        return savedProduct.id();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProduct(GetProductQuery query) {
        Product product = productRepository.findById(query.productId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + query.productId().value()));
        return ProductResponse.from(product);
    }

    @Override
    @Transactional
    public void changeProductPrice(ChangeProductPriceCommand command) {
        Product product = productRepository.findById(command.productId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + command.productId().value()));

        product.changePrice(command.newPrice());
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void updateProductDetails(UpdateProductDetailsCommand command) {
        Product product = productRepository.findById(command.productId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + command.productId().value()));

        if (command.detailsJson() != null && !command.detailsJson().isBlank()) {
            product.updateDetails(ProductDetails.of(command.detailsJson()));
        } else {
            product.updateDetails(null);
        }
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void attachProductImage(AttachProductImageCommand command) {
        Product product = productRepository.findById(command.productId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + command.productId().value()));

        ProductImage image = ProductImage.of(
                command.content(),
                command.mimeType(),
                command.filename(),
                command.charset()
        );

        product.attachImage(image);
        productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<ProductId, Money> getProductPrices(List<ProductId> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }
        return productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::id, Product::unitPrice));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<ProductId, String> getProductNames(List<ProductId> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }
        return productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::id, Product::name));
    }
}
