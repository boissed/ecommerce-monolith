package com.ecommerce.product.domain;

import com.ecommerce.product.domain.exception.ProductValidationException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Objects;

public record ProductImage(
        byte[] content,
        String mimeType,
        String filename,
        String charset,
        LocalDateTime lastUpdated
) {

    public ProductImage {
        if (content == null || content.length == 0) {
            throw new ProductValidationException("Image content cannot be empty");
        }
        if (mimeType == null || mimeType.isBlank()) {
            throw new ProductValidationException("Image MIME type cannot be blank");
        }
        if (filename == null || filename.isBlank()) {
            throw new ProductValidationException("Image filename cannot be blank");
        }
    }

    public static ProductImage of(byte[] content, String mimeType, String filename, String charset) {
        return new ProductImage(content, mimeType, filename, charset, LocalDateTime.now());
    }

    public static ProductImage reconstitute(byte[] content, String mimeType, String filename, String charset, LocalDateTime lastUpdated) {
        return new ProductImage(content, mimeType, filename, charset, lastUpdated);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductImage that = (ProductImage) o;
        return Arrays.equals(content, that.content)
                && Objects.equals(mimeType, that.mimeType)
                && Objects.equals(filename, that.filename)
                && Objects.equals(charset, that.charset);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(mimeType, filename, charset);
        result = 31 * result + Arrays.hashCode(content);
        return result;
    }
}
