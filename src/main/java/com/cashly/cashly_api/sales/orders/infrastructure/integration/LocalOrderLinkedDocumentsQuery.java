package com.cashly.cashly_api.sales.orders.infrastructure.integration;

import com.cashly.cashly_api.sales.orders.application.dto.response.LinkedDocumentResponse;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderLinkedDocumentsQuery;
import com.cashly.cashly_api.sales.quotes.domain.entity.Quote;
import com.cashly.cashly_api.sales.quotes.domain.repository.QuoteRepository;
import com.cashly.cashly_api.shared.dto.PageResponse;
import com.cashly.cashly_api.shared.dto.PageResponses;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
public class LocalOrderLinkedDocumentsQuery implements OrderLinkedDocumentsQuery {

    private final QuoteRepository quotes;
    private final EntityManager entityManager;

    public LocalOrderLinkedDocumentsQuery(QuoteRepository quotes,
            EntityManager entityManager) {
        this.quotes = quotes;
        this.entityManager = entityManager;
    }

    @Override
    public PageResponse<LinkedDocumentResponse> findLinkedQuotes(UUID orderId,
            int page, int size, String sort) {
        Comparator<Quote> comparator = quoteComparator(sort);
        List<LinkedDocumentResponse> all = quotes.findByOrderId(orderId)
                .stream().sorted(comparator).map(this::toQuoteDocument).toList();
        return PageResponses.page(all, page, size);
    }

    @Override
    public PageResponse<LinkedDocumentResponse> findLinkedInvoices(UUID orderId,
            int page, int size, String sort) {
        String orderBy = invoiceOrderBy(sort);
        String from = """
                FROM invoices i
                JOIN invoice_order_links l ON l.invoice_id = i.id
                WHERE l.order_id = :orderId
                """;
        Query countQuery = entityManager.createNativeQuery(
                "SELECT COUNT(*) " + from);
        countQuery.setParameter("orderId", orderId);
        long total = ((Number) countQuery.getSingleResult()).longValue();

        Query dataQuery = entityManager.createNativeQuery("""
                SELECT BIN_TO_UUID(i.id), i.invoice_number, i.status,
                       i.subtotal,
                       (SELECT COUNT(*) FROM invoice_lines il
                        WHERE il.invoice_id = i.id),
                       i.created_at, i.issue_date, i.due_date
                """ + from + " ORDER BY " + orderBy);
        dataQuery.setParameter("orderId", orderId);
        dataQuery.setFirstResult(page * size);
        dataQuery.setMaxResults(size);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = dataQuery.getResultList();
        List<LinkedDocumentResponse> content = rows.stream()
                .map(this::toInvoiceDocument).toList();
        int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        return new PageResponse<>(content, total, totalPages, size, page,
                page == 0, page >= totalPages - 1, content.isEmpty());
    }

    @Override
    public boolean hasLinkedQuotes(UUID orderId) {
        return !quotes.findByOrderId(orderId).isEmpty();
    }

    @Override
    public boolean hasLinkedInvoices(UUID orderId) {
        Query query = entityManager.createNativeQuery(
                "SELECT COUNT(*) FROM invoice_order_links WHERE order_id = :orderId");
        query.setParameter("orderId", orderId);
        return ((Number) query.getSingleResult()).longValue() > 0;
    }

    private LinkedDocumentResponse toQuoteDocument(Quote quote) {
        return new LinkedDocumentResponse(quote.getId(),
                quote.getQuoteNumber().value(), "QUOTE",
                quote.getStatus().name(), statusLabel(quote.getStatus().name()),
                quote.getSubtotal(), quote.getLines().size(),
                quote.getCreatedAt(),
                quote.getCreatedAt() == null
                        ? null
                        : LocalDate.ofInstant(quote.getCreatedAt(),
                                java.time.ZoneId.systemDefault()),
                quote.getExpiryDate());
    }

    private LinkedDocumentResponse toInvoiceDocument(Object[] row) {
        Object created = row[5];
        Instant createdAt = created instanceof Timestamp timestamp
                ? timestamp.toInstant()
                : created instanceof java.sql.Date date
                        ? date.toInstant()
                        : null;
        return new LinkedDocumentResponse(UUID.fromString((String) row[0]),
                (String) row[1], "INVOICE", (String) row[2],
                statusLabel((String) row[2]), (BigDecimal) row[3],
                ((Number) row[4]).intValue(), createdAt,
                row[6] instanceof Date date ? date.toLocalDate() : null,
                row[7] instanceof Date date ? date.toLocalDate() : null);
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

    private static Comparator<Quote> quoteComparator(String sort) {
        String field = sort == null ? "createdAt" : sort.split(",")[0];
        boolean desc = sort != null && sort.toLowerCase().contains(",desc");
        Comparator<Quote> comparator = switch (field) {
            case "number" -> Comparator.comparing(q -> q.getQuoteNumber().value());
            case "total" -> Comparator.comparing(Quote::getSubtotal);
            default -> Comparator.comparing(Quote::getCreatedAt);
        };
        return desc ? comparator.reversed() : comparator;
    }

    private static String invoiceOrderBy(String sort) {
        String field = sort == null ? "createdAt" : sort.split(",")[0];
        boolean desc = sort != null && sort.toLowerCase().contains(",desc");
        String column = switch (field) {
            case "number" -> "i.invoice_number";
            case "total" -> "i.subtotal";
            case "issueDate" -> "i.issue_date";
            case "dueDate" -> "i.due_date";
            default -> "i.created_at";
        };
        return column + (desc ? " DESC" : " ASC");
    }
}
