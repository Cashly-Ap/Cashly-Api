package com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.response;

import java.math.BigDecimal;

public record StockReportResponse(String warehouseName, String productName,
        String sku, String categoryName, BigDecimal quantity,
        BigDecimal minimumStock, String status, String baseUnit) {
    public StockReportResponse(String warehouseName, String productName,
            String sku, String categoryName, BigDecimal quantity,
            BigDecimal minimumStock, String status) {
        this(warehouseName, productName, sku, categoryName, quantity,
                minimumStock, status, null);
    }
}
