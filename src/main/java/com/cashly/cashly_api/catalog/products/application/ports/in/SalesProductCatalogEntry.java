package com.cashly.cashly_api.catalog.products.application.ports.in;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record SalesProductCatalogEntry(UUID id, String code, String name,
        UUID categoryId, String categoryName, boolean composite, boolean active,
        String photo, BigDecimal customerPrice, BigDecimal totalStock,
        List<Stock> stock, boolean sellByLot, String lotType,
        Integer unitsPerLot) {
    public SalesProductCatalogEntry {
        stock = List.copyOf(stock);
    }

    public SalesProductCatalogEntry(UUID id, String code, String name,
            UUID categoryId, String categoryName, boolean composite,
            boolean active, String photo, BigDecimal customerPrice,
            BigDecimal totalStock, List<Stock> stock) {
        this(id, code, name, categoryId, categoryName, composite, active, photo,
                customerPrice, totalStock, stock, false, null, null);
    }

    public record Stock(UUID warehouseId, String warehouseCode,
            String warehouseName, BigDecimal quantity, BigDecimal reserved,
            BigDecimal available) {
    }
}
