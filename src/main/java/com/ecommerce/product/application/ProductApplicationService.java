package com.ecommerce.product.application;

import com.ecommerce.shared.domain.ProductId;

public interface ProductApplicationService {
    ProductId createProduct(CreateProductCommand command);
    ProductResponse getProduct(GetProductQuery query);
}
