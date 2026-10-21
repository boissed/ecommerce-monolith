package com.ecommerce.product.infrastructure.persistence;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PRODUCTS")
public class ProductJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PRODUCT_ID")
    private Long id;

    @Column(name = "PRODUCT_NAME", nullable = false, length = 255)
    private String name;

    @Column(name = "UNIT_PRICE", precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Lob
    @Column(name = "PRODUCT_DETAILS", columnDefinition = "BLOB")
    private byte[] productDetails;

    @Lob
    @Column(name = "PRODUCT_IMAGE", columnDefinition = "BLOB")
    private byte[] productImage;

    @Column(name = "IMAGE_MIME_TYPE", length = 512)
    private String imageMimeType;

    @Column(name = "IMAGE_FILENAME", length = 512)
    private String imageFilename;

    @Column(name = "IMAGE_CHARSET", length = 512)
    private String imageCharset;

    @Column(name = "IMAGE_LAST_UPDATED")
    private LocalDateTime imageLastUpdated;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public byte[] getProductDetails() {
        return productDetails;
    }

    public void setProductDetails(byte[] productDetails) {
        this.productDetails = productDetails;
    }

    public byte[] getProductImage() {
        return productImage;
    }

    public void setProductImage(byte[] productImage) {
        this.productImage = productImage;
    }

    public String getImageMimeType() {
        return imageMimeType;
    }

    public void setImageMimeType(String imageMimeType) {
        this.imageMimeType = imageMimeType;
    }

    public String getImageFilename() {
        return imageFilename;
    }

    public void setImageFilename(String imageFilename) {
        this.imageFilename = imageFilename;
    }

    public String getImageCharset() {
        return imageCharset;
    }

    public void setImageCharset(String imageCharset) {
        this.imageCharset = imageCharset;
    }

    public LocalDateTime getImageLastUpdated() {return imageLastUpdated; }

    public void setImageLastUpdated(LocalDateTime imageLastUpdated) {
        this.imageLastUpdated = imageLastUpdated;
    }
}
