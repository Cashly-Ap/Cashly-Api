package com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.query.model;

import java.util.List;
import java.util.UUID;

public record StockPdfQuery(List<UUID> warehouseIds, UUID categoryId,
        Boolean withStock, Boolean lowStock) {
}
