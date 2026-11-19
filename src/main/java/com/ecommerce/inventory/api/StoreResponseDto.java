package com.ecommerce.inventory.api;

import com.ecommerce.inventory.application.StoreResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record StoreResponseDto(
        Long id,
        String storeName,
        String webAddress,
        String physicalAddress,
        BigDecimal latitude,
        BigDecimal longitude,
        boolean hasLogo,
        String logoFilename,
        String logoMimeType
) {
    public static StoreResponseDto from(StoreResponse response) {
        return new StoreResponseDto(
                response.id().value(),
                response.storeName(),
                response.webAddress(),
                response.physicalAddress(),
                response.latitude(),
                response.longitude(),
                response.hasLogo(),
                response.logoFilename(),
                response.logoMimeType()
        );
    }
}
