package com.cashly.cashly_api.catalog.products.reporting.application.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CommercialCatalogResponse(UUID productId, String productName,
        String sku, String description, String photo, UUID categoryId,
        String categoryName, BigDecimal price, BigDecimal taxRate,
        BigDecimal pvp, BigDecimal stock, String priceTypeName,
        String baseUnit) {
    public CommercialCatalogResponse(UUID productId, String productName,
            String sku, String description, String photo, UUID categoryId,
            String categoryName, BigDecimal price, BigDecimal taxRate,
            BigDecimal pvp, BigDecimal stock, String priceTypeName) {
        this(productId, productName, sku, description, photo, categoryId,
                categoryName, price, taxRate, pvp, stock, priceTypeName, null);
    }
}
