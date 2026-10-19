package com.ecommerce.product.domain;

import com.ecommerce.shared.domain.ProductId;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    Product save(Product product);
    Optional<Product> findById(ProductId id);
    List<Product> findAllById(Iterable<ProductId> ids);
}