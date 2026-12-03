package com.cashly.cashly_api.sales.quotes.application.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record QuoteDetailResponse(UUID id, String quoteNumber, UUID customerId,
        String customerName, String customerRif, UUID createdBy,
        String createdByName, String status, LocalDate expiryDate, String notes,
        BigDecimal subtotal, UUID orderId, String orderNumber, UUID invoiceId,
        String invoiceNumber, Instant cancelledAt, String cancelledReason,
        Instant createdAt, Instant updatedAt,
        List<QuoteLineDetailResponse> lines, boolean hasLinkedOrder,
        boolean hasLinkedInvoice) {

    public QuoteDetailResponse(UUID id, String quoteNumber, UUID customerId,
            String customerName, String customerRif, UUID createdBy,
            String createdByName, String status, LocalDate expiryDate,
            String notes, BigDecimal subtotal, UUID orderId, String orderNumber,
            UUID invoiceId, String invoiceNumber, Instant cancelledAt,
            String cancelledReason, Instant createdAt, Instant updatedAt,
            List<QuoteLineDetailResponse> lines) {
        this(id, quoteNumber, customerId, customerName, customerRif, createdBy,
                createdByName, status, expiryDate, notes, subtotal, orderId,
                orderNumber, invoiceId, invoiceNumber, cancelledAt,
                cancelledReason, createdAt, updatedAt, lines, false, false);
    }
}
