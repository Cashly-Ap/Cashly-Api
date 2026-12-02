package com.cashly.cashly_api.procurement.purchases.reporting.application.dto.model;

import java.util.UUID;
import java.time.LocalDate;

public record PurchaseReportFilter(LocalDate dateFrom, LocalDate dateTo,
        UUID supplierId, java.util.List<String> statuses,
        java.util.List<UUID> productIds, java.util.List<UUID> categoryIds) {
}
