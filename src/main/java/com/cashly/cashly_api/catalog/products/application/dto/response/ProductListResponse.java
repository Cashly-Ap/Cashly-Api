package com.cashly.cashly_api.catalog.products.application.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ProductListResponse(String id, String code, String name,
        String categoryId, String categoryName, boolean composite,
        boolean active, BigDecimal purchasePrice, BigDecimal taxRate,
        List<ProductPriceListItem> productPrices, boolean deletable,
        String baseUnit, boolean sellByLot, String lotType,
        Integer unitsPerLot) {
    public ProductListResponse(String id, String code, String name,
            String categoryId, String categoryName, boolean composite,
            boolean active, BigDecimal purchasePrice, BigDecimal taxRate,
            List<ProductPriceListItem> productPrices, boolean deletable) {
        this(id, code, name, categoryId, categoryName, composite, active,
                purchasePrice, taxRate, productPrices, deletable, "UNIT",
                false, null, null);
    }

    public ProductListResponse(String id, String code, String name,
            String categoryId, String categoryName, boolean composite,
            boolean active, BigDecimal purchasePrice, BigDecimal taxRate,
            List<ProductPriceListItem> productPrices, boolean deletable,
            String baseUnit) {
        this(id, code, name, categoryId, categoryName, composite, active,
                purchasePrice, taxRate, productPrices, deletable, baseUnit,
                false, null, null);
    }

    public record ProductPriceListItem(String priceTypeId, BigDecimal price) {
    }
}
