package com.ecommerce.inventory.domain;

import java.time.LocalDate;

public record StoreLogo(
        byte[] content,
        String mimeType,
        String filename,
        String charset,
        LocalDate lastUpdated
) {
}