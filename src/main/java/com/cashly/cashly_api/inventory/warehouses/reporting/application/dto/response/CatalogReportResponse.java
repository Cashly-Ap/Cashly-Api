package com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CatalogReportResponse(UUID productId, String productName,
        String sku, UUID categoryId, String categoryName, Boolean composite,
        BigDecimal quantity, BigDecimal minimumStock, Boolean active,
        String baseUnit) {
    public CatalogReportResponse(UUID productId, String productName, String sku,
            UUID categoryId, String categoryName, Boolean composite,
            BigDecimal quantity, BigDecimal minimumStock, Boolean active) {
        this(productId, productName, sku, categoryId, categoryName, composite,
                quantity, minimumStock, active, null);
    }
}
