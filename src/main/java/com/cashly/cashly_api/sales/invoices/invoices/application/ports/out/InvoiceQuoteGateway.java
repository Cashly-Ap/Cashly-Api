package com.cashly.cashly_api.sales.invoices.invoices.application.ports.out;

import java.util.Optional;
import java.util.UUID;

public interface InvoiceQuoteGateway {
    Optional<Quote> findQuote(UUID quoteId);

    void markAsConvertedToInvoice(UUID quoteId, UUID invoiceId,
            String invoiceNumber);

    void revertInvoiceLink(UUID quoteId);

    record Quote(UUID id, String number, UUID customerId, String status) {
    }
}
