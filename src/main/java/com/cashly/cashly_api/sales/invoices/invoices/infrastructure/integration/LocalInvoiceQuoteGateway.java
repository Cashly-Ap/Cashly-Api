package com.cashly.cashly_api.sales.invoices.invoices.infrastructure.integration;

import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceQuoteGateway;
import com.cashly.cashly_api.sales.quotes.domain.repository.QuoteRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class LocalInvoiceQuoteGateway implements InvoiceQuoteGateway {
    private final QuoteRepository quotes;

    public LocalInvoiceQuoteGateway(QuoteRepository quotes) {
        this.quotes = quotes;
    }

    @Override
    public Optional<Quote> findQuote(UUID quoteId) {
        return quotes.findById(quoteId).map(quote -> new Quote(quote.getId(),
                quote.getQuoteNumber().value(), quote.getCustomerId(),
                quote.getStatus().name()));
    }

    @Override
    public void markAsConvertedToInvoice(UUID quoteId, UUID invoiceId,
            String invoiceNumber) {
        var quote = quotes.findById(quoteId).orElseThrow(
                () -> new IllegalArgumentException("Quote not found: " + quoteId));
        quote.markConvertedToInvoice(invoiceId, invoiceNumber);
        quotes.save(quote);
    }

    @Override
    public void revertInvoiceLink(UUID quoteId) {
        var quote = quotes.findById(quoteId).orElseThrow(
                () -> new IllegalArgumentException("Quote not found: " + quoteId));
        quote.revertFromInvoiced();
        quotes.save(quote);
    }
}
