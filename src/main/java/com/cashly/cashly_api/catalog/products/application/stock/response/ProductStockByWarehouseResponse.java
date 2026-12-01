package com.cashly.cashly_api.catalog.products.application.stock.response;

import com.cashly.cashly_api.catalog.products.application.ports.out.ProductWarehouseStockGateway.Stock;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductStockByWarehouseResponse(String warehouseId,
        String warehouseName, BigDecimal quantity, BigDecimal minimumStock,
        LocalDateTime lastMovementAt) {
    public static ProductStockByWarehouseResponse from(Stock stock) {
        return new ProductStockByWarehouseResponse(
                stock.warehouseId().toString(), stock.warehouseName(),
                stock.quantity(), stock.minimumStock(),
                stock.lastMovementAt());
    }
}
