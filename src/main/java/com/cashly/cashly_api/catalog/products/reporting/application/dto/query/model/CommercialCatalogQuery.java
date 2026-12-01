package com.cashly.cashly_api.catalog.products.reporting.application.dto.query.model;

import java.util.List;
import java.util.UUID;

public record CommercialCatalogQuery(String search, List<UUID> categoryIds,
        List<UUID> warehouseIds, UUID priceTypeId, Boolean active,
        boolean showStock) {
}
