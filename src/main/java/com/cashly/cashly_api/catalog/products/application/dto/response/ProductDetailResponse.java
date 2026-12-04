package com.cashly.cashly_api.catalog.products.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductDetailResponse(String id, String code, String name,
        String description, String categoryId, String categoryName,
        boolean composite, boolean active, String photo,
        BigDecimal purchasePrice, BigDecimal taxRate,
        List<ComponentResponse> components,
        List<ProductPriceDetailResponse> productPrices, LocalDateTime createdAt,
        LocalDateTime updatedAt, String baseUnit, boolean sellByLot,
        String lotType, Integer unitsPerLot) {
    public ProductDetailResponse(String id, String code, String name,
            String description, String categoryId, String categoryName,
            boolean composite, boolean active, String photo,
            BigDecimal purchasePrice, BigDecimal taxRate,
            List<ComponentResponse> components,
            List<ProductPriceDetailResponse> productPrices,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, code, name, description, categoryId, categoryName, composite,
                active, photo, purchasePrice, taxRate, components,
                productPrices, createdAt, updatedAt, "UNIT", false, null, null);
    }

    public ProductDetailResponse(String id, String code, String name,
            String description, String categoryId, String categoryName,
            boolean composite, boolean active, String photo,
            BigDecimal purchasePrice, BigDecimal taxRate,
            List<ComponentResponse> components,
            List<ProductPriceDetailResponse> productPrices,
            LocalDateTime createdAt, LocalDateTime updatedAt, String baseUnit) {
        this(id, code, name, description, categoryId, categoryName, composite,
                active, photo, purchasePrice, taxRate, components,
                productPrices, createdAt, updatedAt, baseUnit, false, null,
                null);
    }

    public record ComponentResponse(String id, String componentProductId,
            String componentProductCode, String componentProductName,
            BigDecimal quantity) {
    }
}
