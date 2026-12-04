package com.cashly.cashly_api.catalog.products.application.ports.in;

import java.util.UUID;

public record StockCatalogSummary(UUID id, String code, String name,
        boolean sellByLot, String lotType, Integer unitsPerLot) {
    public StockCatalogSummary(UUID id, String code, String name) {
        this(id, code, name, false, null, null);
    }
}
