package com.cashly.cashly_api.catalog.products.application.ports.in;

import java.util.UUID;

public record StockCatalogSummary(UUID id, String code, String name) {
}
