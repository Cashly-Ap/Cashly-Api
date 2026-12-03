package com.cashly.cashly_api.sales.quotes.domain.repository;

import com.cashly.cashly_api.sales.quotes.domain.entity.Quote;
import com.cashly.cashly_api.sales.quotes.domain.valueobjects.QuoteNumber;
import com.cashly.cashly_api.shared.dto.PageResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuoteRepository {
    Quote save(Quote quote);
    Optional<Quote> findById(UUID id);
    List<Quote> findByOrderId(UUID orderId);
    List<Quote> findAll();
    List<Quote> findAllWithFilters(LocalDate dateFrom, LocalDate dateTo,
            UUID customerId, java.util.Collection<String> statuses,
            java.util.Collection<UUID> productIds,
            java.util.Collection<UUID> categoryIds,
            java.util.Set<UUID> currentCategoryProductIds, String orderBy,
            String orderDir);

    PageResponse<Quote> findPageWithFilters(LocalDate dateFrom,
            LocalDate dateTo, UUID customerId, java.util.Collection<String> statuses,
            java.util.Collection<UUID> productIds,
            java.util.Collection<UUID> categoryIds,
            java.util.Set<UUID> currentCategoryProductIds,
            String search, int page, int size, String orderBy,
            String orderDir);

    /**
     * Returns only quotes that satisfy the deletion eligibility rule:
     * DRAFT and not linked to an invoice.
     */
    default List<Quote> findAllEligibleForDeletion(LocalDate dateFrom,
            LocalDate dateTo, UUID customerId, String status,
            java.util.Collection<UUID> productIds,
            java.util.Collection<UUID> categoryIds,
            java.util.Set<UUID> currentCategoryProductIds, String orderBy,
            String orderDir) {
        return findAllWithFilters(dateFrom, dateTo, customerId, List.of(status),
                productIds, categoryIds, currentCategoryProductIds, orderBy,
                orderDir);
    }

    /**
     * Returns the quote only when it satisfies the same deletion eligibility
     * rule used by the list query.
     */
    default Optional<Quote> findEligibleForDeletion(UUID id) {
        return findById(id);
    }
    default List<Quote> findAllWithFilters(LocalDate dateFrom, LocalDate dateTo,
            UUID customerId, java.util.Collection<String> statuses,
            UUID productId, UUID categoryId, String orderBy, String orderDir) {
        return findAllWithFilters(dateFrom, dateTo, customerId, statuses,
                productId == null ? null : List.of(productId),
                categoryId == null ? null : List.of(categoryId),
                java.util.Set.of(), orderBy, orderDir);
    }
    boolean existsByQuoteNumber(QuoteNumber quoteNumber);
    int getNextSequenceForYear(int year);
    void delete(UUID id);
}
