package com.ecommerce.product.application;

import com.ecommerce.shared.domain.ProductId;

public interface ProductApplicationService {
    ProductId createProduct(CreateProductCommand command);
    ProductResponse getProduct(GetProductQuery query);
    void changeProductPrice(ChangeProductPriceCommand command);
    void updateProductDetails(UpdateProductDetailsCommand command);
    void attachProductImage(AttachProductImageCommand command);
}
