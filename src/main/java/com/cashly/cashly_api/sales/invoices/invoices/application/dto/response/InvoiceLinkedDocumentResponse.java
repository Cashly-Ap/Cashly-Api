package com.cashly.cashly_api.sales.invoices.invoices.application.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record InvoiceLinkedDocumentResponse(UUID id, String number, String type,
        String status, String statusLabel, BigDecimal total, int lineCount,
        Instant createdAt, LocalDate issueDate, LocalDate dueDate) {
}
