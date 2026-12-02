package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;

public record InvoiceReportFilter(LocalDate dateFrom, LocalDate dateTo,
        UUID customerId, List<String> statuses, List<UUID> productIds,
        List<UUID> categoryIds) {
    public InvoiceReportFilter {
        statuses = statuses == null ? null : List.copyOf(statuses);
        productIds = productIds == null ? null : List.copyOf(productIds);
        categoryIds = categoryIds == null ? null : List.copyOf(categoryIds);
    }
}
