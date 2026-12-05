package com.cashly.cashly_api.catalog.products.application.ports.in;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record StockCatalogEntry(UUID id, String code, String name,
        String baseUnit, boolean composite, List<Component> components,
        boolean sellByLot, String lotType, Integer unitsPerLot) {
    public StockCatalogEntry {
        components = List.copyOf(components);
    }

    public StockCatalogEntry(UUID id, String code, String name,
            boolean composite, List<Component> components) {
        this(id, code, name, "UNIT", composite, components, false, null,
                null);
    }

    public record Component(UUID productId, BigDecimal quantity) {
    }
}
