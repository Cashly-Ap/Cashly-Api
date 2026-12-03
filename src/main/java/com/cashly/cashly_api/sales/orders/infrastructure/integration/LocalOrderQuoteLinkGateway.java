package com.cashly.cashly_api.sales.orders.infrastructure.integration;

import com.cashly.cashly_api.sales.orders.application.ports.out.OrderQuoteLinkGateway;
import com.cashly.cashly_api.sales.quotes.domain.entity.Quote;
import com.cashly.cashly_api.sales.quotes.domain.repository.QuoteRepository;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
public class LocalOrderQuoteLinkGateway implements OrderQuoteLinkGateway {

    private final QuoteRepository quotes;

    public LocalOrderQuoteLinkGateway(QuoteRepository quotes) {
        this.quotes = quotes;
    }

    @Override
    public void linkQuotes(UUID orderId, String orderNumber, UUID customerId,
            List<UUID> quoteIds) {
        if (quoteIds == null || quoteIds.isEmpty()) {
            return;
        }
        Set<UUID> unique = new LinkedHashSet<>(quoteIds);
        if (unique.size() != quoteIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate quote ids are not allowed");
        }
        for (UUID quoteId : unique) {
            Quote quote = quotes.findById(quoteId).orElseThrow(
                    () -> new IllegalArgumentException(
                            "Quote not found: " + quoteId));
            if (!customerId.equals(quote.getCustomerId())) {
                throw new IllegalArgumentException(
                        "Quote does not belong to the order customer: "
                                + quoteId);
            }
            if (!quote.getStatus().name().equals("DRAFT")) {
                throw new IllegalArgumentException(
                        "Only draft quotes can be linked to an order: "
                                + quoteId);
            }
            quote.markConvertedToOrder(orderId, orderNumber);
            quotes.save(quote);
        }
    }

    @Override
    public void replaceQuotes(UUID orderId, String orderNumber,
            UUID customerId, List<UUID> quoteIds) {
        Set<UUID> requested = quoteIds == null
                ? Set.of()
                : new LinkedHashSet<>(quoteIds);
        List<Quote> current = quotes.findByOrderId(orderId);
        Set<UUID> currentIds = current.stream().map(Quote::getId)
                .collect(java.util.stream.Collectors.toSet());
        for (Quote quote : current) {
            if (!requested.contains(quote.getId())
                    && quote.getStatus().name().equals("CONVERTED_TO_ORDER")) {
                quote.revertFromOrder();
                quotes.save(quote);
            }
        }
        List<UUID> added = requested.stream()
                .filter(id -> !currentIds.contains(id)).toList();
        linkQuotes(orderId, orderNumber, customerId, added);
    }

    @Override
    public void revertQuotes(UUID orderId) {
        for (Quote quote : quotes.findByOrderId(orderId)) {
            if (quote.getStatus().name().equals("CONVERTED_TO_ORDER")) {
                quote.revertFromOrder();
                quotes.save(quote);
            }
        }
    }
}
