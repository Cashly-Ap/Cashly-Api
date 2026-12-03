package com.cashly.cashly_api.sales.invoices.invoices.infrastructure.integration;

import com.cashly.cashly_api.sales.invoices.invoices.application.dto.response.InvoiceLinkedDocumentResponse;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceLinkedDocumentsQuery;
import com.cashly.cashly_api.sales.invoices.invoices.domain.entity.Invoice;
import com.cashly.cashly_api.sales.invoices.invoices.domain.exceptions.InvoiceNotFoundException;
import com.cashly.cashly_api.sales.invoices.invoices.domain.repository.InvoiceRepository;
import com.cashly.cashly_api.sales.invoices.invoices.domain.valueobjects.InvoiceId;
import com.cashly.cashly_api.sales.orders.domain.entity.Order;
import com.cashly.cashly_api.sales.orders.domain.repository.OrderRepository;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderId;
import com.cashly.cashly_api.sales.quotes.domain.entity.Quote;
import com.cashly.cashly_api.sales.quotes.domain.repository.QuoteRepository;
import com.cashly.cashly_api.shared.dto.PageResponse;
import com.cashly.cashly_api.shared.dto.PageResponses;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
public class LocalInvoiceLinkedDocumentsQuery
        implements
            InvoiceLinkedDocumentsQuery {

    private final InvoiceRepository invoices;
    private final OrderRepository orders;
    private final QuoteRepository quotes;

    public LocalInvoiceLinkedDocumentsQuery(InvoiceRepository invoices,
            OrderRepository orders, QuoteRepository quotes) {
        this.invoices = invoices;
        this.orders = orders;
        this.quotes = quotes;
    }

    @Override
    public PageResponse<InvoiceLinkedDocumentResponse> findLinkedOrders(
            UUID invoiceId, int page, int size, String sort) {
        Invoice invoice = invoice(invoiceId);
        Set<UUID> ids = new LinkedHashSet<>(invoice.getOrderIds());
        if (invoice.getOrderId() != null) {
            ids.add(invoice.getOrderId());
        }
        Comparator<Order> comparator = orderComparator(sort);
        List<InvoiceLinkedDocumentResponse> all = ids.stream()
                .map(id -> orders.findById(OrderId.of(id)))
                .flatMap(java.util.Optional::stream)
                .sorted(comparator).map(this::toOrderDocument).toList();
        return PageResponses.page(all, page, size);
    }

    @Override
    public PageResponse<InvoiceLinkedDocumentResponse> findLinkedQuotes(
            UUID invoiceId, int page, int size, String sort) {
        Invoice invoice = invoice(invoiceId);
        Comparator<Quote> comparator = quoteComparator(sort);
        List<InvoiceLinkedDocumentResponse> all = invoice.getQuoteIds().stream()
                .distinct().map(quotes::findById)
                .flatMap(java.util.Optional::stream)
                .sorted(comparator).map(this::toQuoteDocument).toList();
        return PageResponses.page(all, page, size);
    }

    private Invoice invoice(UUID invoiceId) {
        return invoices.findById(InvoiceId.of(invoiceId))
                .orElseThrow(() -> new InvoiceNotFoundException(invoiceId));
    }

    private InvoiceLinkedDocumentResponse toOrderDocument(Order order) {
        LocalDate created = order.getCreatedAt() == null
                ? null
                : order.getCreatedAt().toLocalDate();
        return new InvoiceLinkedDocumentResponse(order.getId().value(),
                order.getOrderNumber().value(), "ORDER",
                order.getStatus().name(), statusLabel(order.getStatus().name()),
                order.getSubtotal(), order.getLines().size(),
                toInstant(order.getCreatedAt()), created, created);
    }

    private InvoiceLinkedDocumentResponse toQuoteDocument(Quote quote) {
        LocalDate created = quote.getCreatedAt() == null
                ? null
                : LocalDate.ofInstant(quote.getCreatedAt(),
                        ZoneId.systemDefault());
        return new InvoiceLinkedDocumentResponse(quote.getId(),
                quote.getQuoteNumber().value(), "QUOTE",
                quote.getStatus().name(), statusLabel(quote.getStatus().name()),
                quote.getSubtotal(), quote.getLines().size(),
                quote.getCreatedAt(), created, quote.getExpiryDate());
    }

    private static Instant toInstant(java.time.LocalDateTime value) {
        return value == null ? null : value.atZone(ZoneId.systemDefault()).toInstant();
    }

    private static String statusLabel(String status) {
        return switch (status) {
            case "CONVERTED_TO_ORDER" -> "Convertido a Pedido";
            case "CONVERTED_TO_INVOICE" -> "Convertido a Factura";
            case "DRAFT" -> "Borrador";
            case "CONFIRMED" -> "Confirmado";
            case "INVOICED" -> "Facturado";
            case "CANCELLED" -> "Cancelado";
            default -> status;
        };
    }

    private static Comparator<Order> orderComparator(String sort) {
        boolean desc = sort != null && sort.toLowerCase().contains(",desc");
        Comparator<Order> comparator = Comparator.comparing(Order::getCreatedAt);
        return desc ? comparator.reversed() : comparator;
    }

    private static Comparator<Quote> quoteComparator(String sort) {
        boolean desc = sort != null && sort.toLowerCase().contains(",desc");
        Comparator<Quote> comparator = Comparator.comparing(Quote::getCreatedAt);
        return desc ? comparator.reversed() : comparator;
    }
}
