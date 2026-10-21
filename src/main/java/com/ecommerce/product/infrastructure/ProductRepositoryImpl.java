package com.ecommerce.product.infrastructure;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.domain.ProductDetails;
import com.ecommerce.product.domain.ProductImage;
import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.product.infrastructure.persistence.ProductJpaEntity;
import com.ecommerce.product.infrastructure.persistence.SpringDataJpaProductRepository;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryImpl implements ProductRepository {

    private final SpringDataJpaProductRepository jpaRepository;

    @Override
    public Product save(Product product) {
        ProductJpaEntity entity = toJpaEntity(product);
        ProductJpaEntity savedEntity = jpaRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Product> findById(ProductId id) {
        if (id == null || id.value() == null) {
            return Optional.empty();
        }
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public List<Product> findAllById(Iterable<ProductId> ids) {
        List<Long> numericIds = toNumericIds(ids);
        return jpaRepository.findAllById(numericIds).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private ProductJpaEntity toJpaEntity(Product product) {
        ProductJpaEntity entity = new ProductJpaEntity();
        if (product.id() != null) {
            entity.setId(product.id().value());
        }
        entity.setName(product.name());
        entity.setUnitPrice(product.unitPrice() != null ? product.unitPrice().amount() : null);

        if (product.details() != null && product.details().value() != null) {
            entity.setProductDetails(product.details().value().getBytes(StandardCharsets.UTF_8));
        } else {
            entity.setProductDetails(null);
        }

        if (product.image() != null) {
            entity.setProductImage(product.image().content());
            entity.setImageMimeType(product.image().mimeType());
            entity.setImageFilename(product.image().filename());
            entity.setImageCharset(product.image().charset());
            entity.setImageLastUpdated(product.image().lastUpdated());
        } else {
            entity.setProductImage(null);
            entity.setImageMimeType(null);
            entity.setImageFilename(null);
            entity.setImageCharset(null);
            entity.setImageLastUpdated(null);
        }

        return entity;
    }

    private Product toDomain(ProductJpaEntity entity) {
        ProductDetails details = null;
        if (entity.getProductDetails() != null && entity.getProductDetails().length > 0) {
            String json = new String(entity.getProductDetails(), StandardCharsets.UTF_8);
            details = ProductDetails.of(json);
        }

        ProductImage image = null;
        if (entity.getProductImage() != null && entity.getProductImage().length > 0) {
            image = ProductImage.reconstitute(
                    entity.getProductImage(),
                    entity.getImageMimeType(),
                    entity.getImageFilename(),
                    entity.getImageCharset(),
                    entity.getImageLastUpdated()
            );
        }

        return Product.reconstitute(
                new ProductId(entity.getId()),
                entity.getName(),
                new Money(entity.getUnitPrice()),
                details,
                image
        );
    }

    private List<Long> toNumericIds(Iterable<ProductId> ids) {
        if (ids == null) {
            return List.of();
        }
        if (ids instanceof List<ProductId> list) {
            return list.stream().map(ProductId::value).toList();
        }
        List<Long> result = new java.util.ArrayList<>();
        for (ProductId id : ids) {
            result.add(id.value());
        }
        return result;
    }
}