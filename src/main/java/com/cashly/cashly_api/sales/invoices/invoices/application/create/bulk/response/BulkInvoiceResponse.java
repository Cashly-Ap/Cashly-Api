package com.cashly.cashly_api.sales.invoices.invoices.application.create.bulk.response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record BulkInvoiceResponse(List<InvoiceItem> invoices) {

    public record InvoiceItem(UUID id, String invoiceNumber, UUID customerId,
            String customerName, String paymentType, LocalDate issueDate,
            LocalDate dueDate) {
    }
}
