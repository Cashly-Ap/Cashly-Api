package com.cashly.cashly_api.sales.orders.application.list.use_case;

import com.cashly.cashly_api.sales.orders.application.dto.response.OrderListResponse;
import com.cashly.cashly_api.sales.orders.application.mappers.OrderMapper;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderProductCatalogGateway;
import com.cashly.cashly_api.sales.orders.domain.entity.Order;
import com.cashly.cashly_api.sales.orders.domain.repository.OrderRepository;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderStatus;

import com.cashly.cashly_api.shared.domain.valueobjects.DocumentAction;
import com.cashly.cashly_api.shared.dto.PageResponse;
import com.cashly.cashly_api.shared.dto.PageResponses;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class GetOrdersUseCase {

    private final OrderRepository orderRepository;
    private final OrderProductCatalogGateway products;

    public GetOrdersUseCase(OrderRepository orderRepository,
            OrderProductCatalogGateway products) {
        this.orderRepository = orderRepository;
        this.products = products;
    }

    public List<OrderListResponse> execute(LocalDate dateFrom, LocalDate dateTo,
            UUID customerId, List<String> statuses, List<UUID> productIds,
            List<UUID> categoryIds,
            String orderBy, String orderDir) {
        var currentCategoryProductIds = currentCategoryProductIds(categoryIds);
        return orderRepository
                .findAllWithFilters(dateFrom, dateTo, customerId, normalize(statuses),
                        normalizeIds(productIds), normalizeIds(categoryIds),
                        currentCategoryProductIds,
                        orderBy, orderDir)
                .stream().map(OrderMapper::toListResponse).toList();
    }
    public List<OrderListResponse> execute(LocalDate dateFrom, LocalDate dateTo,
            UUID customerId, List<String> statuses, List<UUID> productIds,
            List<UUID> categoryIds,
            String orderBy, String orderDir, DocumentAction action) {
        if (action == null)
            return execute(dateFrom, dateTo, customerId, statuses, productIds,
                    categoryIds, orderBy, orderDir);
        String eligibleStatus = switch (action) {
            case EDIT, CONFIRM -> "DRAFT";
            case CANCEL, CONVERT_TO_INVOICE -> "CONFIRMED";
            case DELETE -> "DRAFT";
            default -> throw new IllegalArgumentException(
                    "Unsupported order action: " + action);
        };
        if (statuses != null && !statuses.isEmpty()
                && !statuses.contains("ALL")
                && !statuses.contains(eligibleStatus)) {
            return List.of();
        }
        return execute(dateFrom, dateTo, customerId, List.of(eligibleStatus),
                productIds, categoryIds, orderBy, orderDir);
    }

    public PageResponse<OrderListResponse> executePage(LocalDate dateFrom,
            LocalDate dateTo, UUID customerId, List<String> statuses, List<UUID> productIds,
            List<UUID> categoryIds, String search, int page, int size, String orderBy,
            String orderDir, DocumentAction action) {
        if (action != null) {
            List<OrderListResponse> all = execute(dateFrom, dateTo, customerId,
                    statuses, productIds, categoryIds, orderBy, orderDir, action)
                    .stream().filter(order -> matchesSearch(search,
                            order.orderNumber(), order.customerName()))
                    .toList();
            return PageResponses.page(all, page, size);
        }
        var currentCategoryProductIds = currentCategoryProductIds(categoryIds);
        PageResponse<Order> orders = orderRepository.findPageWithFilters(
                dateFrom, dateTo, customerId, normalize(statuses),
                normalizeIds(productIds), normalizeIds(categoryIds),
                currentCategoryProductIds, search, page, size, orderBy,
                orderDir);
        List<OrderListResponse> content = orders.content().stream()
                .map(OrderMapper::toListResponse).toList();
        return new PageResponse<>(content, orders.totalElements(),
                orders.totalPages(), orders.size(), orders.number(),
                orders.first(), orders.last(), content.isEmpty());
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
