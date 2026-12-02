package com.cashly.cashly_api.sales.quotes.application.ports.in;

import java.util.UUID;
import java.time.LocalDate;

public record QuoteDocumentFilter(LocalDate dateFrom, LocalDate dateTo,
        UUID customerId, java.util.List<String> statuses,
        java.util.List<UUID> productIds, java.util.List<UUID> categoryIds) {
}
