package com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.query.model;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MovementsPdfQuery(List<UUID> warehouseIds, UUID productId,
        List<UUID> categoryIds, List<String> movementTypes,
        LocalDate dateFrom, LocalDate dateTo) {
}
