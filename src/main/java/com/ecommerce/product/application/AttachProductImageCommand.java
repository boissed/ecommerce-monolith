package com.ecommerce.product.application;

import com.ecommerce.shared.domain.ProductId;

public record AttachProductImageCommand(
        ProductId productId,
        byte[] content,
        String mimeType,
        String filename,
        String charset
) {
}
