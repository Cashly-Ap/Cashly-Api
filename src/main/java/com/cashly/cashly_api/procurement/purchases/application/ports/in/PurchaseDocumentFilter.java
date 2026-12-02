package com.cashly.cashly_api.procurement.purchases.application.ports.in;

import java.util.UUID;
import java.time.LocalDate;

public record PurchaseDocumentFilter(LocalDate dateFrom, LocalDate dateTo,
        UUID supplierId, java.util.List<String> statuses,
        java.util.List<UUID> productIds, java.util.List<UUID> categoryIds) {
}
