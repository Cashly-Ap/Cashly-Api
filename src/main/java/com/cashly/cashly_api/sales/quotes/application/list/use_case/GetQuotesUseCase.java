package com.cashly.cashly_api.sales.quotes.application.list.use_case;

import com.cashly.cashly_api.sales.quotes.application.dto.response.QuoteListResponse;
import com.cashly.cashly_api.sales.quotes.application.mappers.QuoteMapper;
import com.cashly.cashly_api.sales.quotes.application.ports.out.QuoteProductCatalogGateway;
import com.cashly.cashly_api.sales.quotes.domain.entity.Quote;
import com.cashly.cashly_api.sales.quotes.domain.repository.QuoteRepository;

import com.cashly.cashly_api.shared.domain.valueobjects.DocumentAction;
import com.cashly.cashly_api.shared.dto.PageResponse;
import com.cashly.cashly_api.shared.dto.PageResponses;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class GetQuotesUseCase {

    private final QuoteRepository quoteRepository;
    private final QuoteProductCatalogGateway products;

    public GetQuotesUseCase(QuoteRepository quoteRepository,
            QuoteProductCatalogGateway products) {
        this.quoteRepository = quoteRepository;
        this.products = products;
    }

    public List<QuoteListResponse> execute(LocalDate dateFrom, LocalDate dateTo,
            UUID customerId, List<String> statuses, List<UUID> productIds,
            List<UUID> categoryIds,
            String orderBy, String orderDir) {
        var currentCategoryProductIds = currentCategoryProductIds(categoryIds);
        return quoteRepository
                .findAllWithFilters(dateFrom, dateTo, customerId, normalize(statuses),
                        normalizeIds(productIds), normalizeIds(categoryIds),
                        currentCategoryProductIds,
                        orderBy, orderDir)
                .stream().map(QuoteMapper::toListResponse).toList();
    }
    public List<QuoteListResponse> execute(LocalDate dateFrom, LocalDate dateTo,
            UUID customerId, List<String> statuses, List<UUID> productIds,
            List<UUID> categoryIds,
            String orderBy, String orderDir, DocumentAction action) {
        if (action == null)
            return execute(dateFrom, dateTo, customerId, statuses, productIds,
                    categoryIds, orderBy, orderDir);
        String eligibleStatus = switch (action) {
            case EDIT, CANCEL, CONVERT_TO_ORDER, CONVERT_TO_INVOICE,
                    DELETE -> "DRAFT";
            default -> throw new IllegalArgumentException(
                    "Unsupported quote action: " + action);
        };
        if (statuses != null && !statuses.isEmpty()
                && !statuses.contains("ALL")
                && !statuses.contains(eligibleStatus)) {
            return List.of();
        }
        if (action == DocumentAction.DELETE) {
            var currentCategoryProductIds = currentCategoryProductIds(categoryIds);
            return quoteRepository.findAllEligibleForDeletion(dateFrom, dateTo,
                    customerId, eligibleStatus, normalizeIds(productIds),
                    normalizeIds(categoryIds),
                    currentCategoryProductIds, orderBy, orderDir).stream()
                    .map(QuoteMapper::toListResponse).toList();
        }
        return execute(dateFrom, dateTo, customerId, List.of(eligibleStatus),
                productIds, categoryIds, orderBy, orderDir);
    }

    public PageResponse<QuoteListResponse> executePage(LocalDate dateFrom,
            LocalDate dateTo, UUID customerId, List<String> statuses, List<UUID> productIds,
            List<UUID> categoryIds, String search, int page, int size, String orderBy,
            String orderDir, DocumentAction action) {
        if (action != null) {
            List<QuoteListResponse> all = execute(dateFrom, dateTo, customerId,
                    statuses, productIds, categoryIds, orderBy, orderDir, action)
                    .stream().filter(quote -> matchesSearch(search,
                            quote.quoteNumber(), quote.customerName(),
                            quote.customerRif()))
                    .toList();
            return PageResponses.page(all, page, size);
        }
        var currentCategoryProductIds = currentCategoryProductIds(categoryIds);
        PageResponse<Quote> quotes = quoteRepository.findPageWithFilters(
                dateFrom, dateTo, customerId, normalize(statuses),
                normalizeIds(productIds), normalizeIds(categoryIds),
                currentCategoryProductIds, search, page, size, orderBy,
                orderDir);
        List<QuoteListResponse> content = quotes.content().stream()
                .map(QuoteMapper::toListResponse).toList();
        return new PageResponse<>(content, quotes.totalElements(),
                quotes.totalPages(), quotes.size(), quotes.number(),
                quotes.first(), quotes.last(), content.isEmpty());
    }

    private java.util.Set<UUID> currentCategoryProductIds(
            List<UUID> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return java.util.Set.of();
        }
        java.util.Set<UUID> ids = new java.util.HashSet<>();
        categoryIds.forEach(id -> ids.addAll(
                products.findProductIdsByCurrentCategory(id)));
        return ids;
    }

    private static java.util.Collection<UUID> normalizeIds(
            List<UUID> ids) {
        return ids == null || ids.isEmpty() ? null : ids;
    }

    private static java.util.Collection<String> normalize(List<String> statuses) {
        if (statuses == null) {
            return List.of("DRAFT");
        }
        if (statuses.isEmpty() || statuses.contains("ALL")) {
            return null;
        }
        return statuses;
    }

    private static boolean matchesSearch(String search, String... values) {
        if (search == null || search.isBlank())
            return true;
        String term = search.trim().toLowerCase();
        return java.util.Arrays.stream(values)
                .filter(java.util.Objects::nonNull)
                .anyMatch(value -> value.toLowerCase().contains(term));
    }

}
