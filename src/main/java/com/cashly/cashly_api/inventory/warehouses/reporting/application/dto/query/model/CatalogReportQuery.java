package com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.query.model;

import java.util.List;
import java.util.UUID;

public record CatalogReportQuery(String search, List<UUID> categoryIds,
        List<UUID> warehouseIds, Boolean composite, Boolean withStock,
        Boolean lowStock, int page, int size) {
}
