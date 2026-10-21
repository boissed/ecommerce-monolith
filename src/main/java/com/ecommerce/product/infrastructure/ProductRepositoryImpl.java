package com.ecommerce.product.infrastructure;

import com.ecommerce.product.domain.Product;

import com.ecommerce.product.domain.ProductRepository;
import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import com.ecommerce.product.infrastructure.persistence.ProductJpaEntity;
import com.ecommerce.product.infrastructure.persistence.SpringDataJpaProductRepository;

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
        // Leaving productDetails and productImage null since they are not initialized in this phase
        return entity;
    }

    private Product toDomain(ProductJpaEntity entity) {
        return Product.reconstitute(
                new ProductId(entity.getId()),
                entity.getName(),
                new Money(entity.getUnitPrice()),
                null, // Details & image not handled in this phase
                null
        );
    }

    private List<Long> toNumericIds(Iterable<ProductId> ids) {
        return ids != null
                ? ((List<ProductId>) ids).stream().map(ProductId::value).toList()
                : List.of();
    }
}
