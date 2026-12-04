package com.cashly.cashly_api.catalog.products.application.transactions.response;

import java.math.BigDecimal;
import java.util.List;

public record ProductWithStockResponse(String id, String code, String name,
        String categoryId, String categoryName, boolean composite,
        boolean active, String photo, String baseUnit, BigDecimal customerPrice,
        BigDecimal totalStock, List<WarehouseStockItem> stock,
        boolean sellByLot, String lotType, Integer unitsPerLot) {
    public ProductWithStockResponse(String id, String code, String name,
            String categoryId, String categoryName, boolean composite,
            boolean active, String photo, String baseUnit,
            BigDecimal customerPrice, BigDecimal totalStock,
            List<WarehouseStockItem> stock) {
        this(id, code, name, categoryId, categoryName, composite, active, photo,
                baseUnit, customerPrice, totalStock, stock, false, null, null);
    }

    public record WarehouseStockItem(String warehouseId, String warehouseCode,
            String warehouseName, BigDecimal quantity, BigDecimal reserved,
            BigDecimal available) {
    }
}
