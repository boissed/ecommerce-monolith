package com.ecommerce.product.application;

import com.ecommerce.shared.domain.Money;
import com.ecommerce.shared.domain.ProductId;

import java.util.List;
import java.util.Map;

public interface ProductService {
    Map<ProductId, Money> getProductPrices(List<ProductId> productIds);
    Map<ProductId, String> getProductNames(List<ProductId> productIds);
}