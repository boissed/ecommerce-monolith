package com.ecommerce.inventory.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "STORES")
@Getter
@Setter
public class StoreJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "STORE_ID")
    private Long id;

    @Column(name = "STORE_NAME", nullable = false, unique = true, length = 255)
    private String storeName;

    @Column(name = "WEB_ADDRESS", length = 100)
    private String webAddress;

    @Column(name = "PHYSICAL_ADDRESS", length = 512)
    private String physicalAddress;

    @Column(name = "LATITUDE", precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(name = "LONGITUDE", precision = 9, scale = 6)
    private BigDecimal longitude;

    @Lob
    @Column(name = "LOGO")
    private byte[] logo;

    @Column(name = "LOGO_MIME_TYPE", length = 512)
    private String logoMimeType;

    @Column(name = "LOGO_FILENAME", length = 512)
    private String logoFilename;

    @Column(name = "LOGO_CHARSET", length = 512)
    private String logoCharset;

    @Column(name = "LOGO_LAST_UPDATED")
    private LocalDate logoLastUpdated;
}