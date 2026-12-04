package com.cashly.cashly_api.catalog.products.domain.valueobjects;

import java.util.UUID;

public record ProductSummary(UUID id, String code, String name,
        boolean sellByLot, String lotType, Integer unitsPerLot) {
    public ProductSummary(UUID id, String code, String name) {
        this(id, code, name, false, null, null);
    }
}
