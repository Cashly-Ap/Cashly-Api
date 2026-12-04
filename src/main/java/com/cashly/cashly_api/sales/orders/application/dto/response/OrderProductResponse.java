package com.cashly.cashly_api.sales.orders.application.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record OrderProductResponse(String id, String code, String name,
        String categoryId, String categoryName, boolean composite,
        boolean active, String photo, BigDecimal customerPrice,
        BigDecimal totalStock, List<WarehouseStockItem> stock,
        boolean sellByLot, String lotType, Integer unitsPerLot) {
    public OrderProductResponse(String id, String code, String name,
            String categoryId, String categoryName, boolean composite,
            boolean active, String photo, BigDecimal customerPrice,
            BigDecimal totalStock, List<WarehouseStockItem> stock) {
        this(id, code, name, categoryId, categoryName, composite, active,
                photo, customerPrice, totalStock, stock, false, null, null);
    }

    public record WarehouseStockItem(String warehouseId, String warehouseCode,
            String warehouseName, BigDecimal quantity, BigDecimal reserved,
            BigDecimal available) {
    }
}
