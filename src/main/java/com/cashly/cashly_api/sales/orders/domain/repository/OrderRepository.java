package com.cashly.cashly_api.sales.orders.domain.repository;

import com.cashly.cashly_api.sales.orders.domain.entity.Order;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderId;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderStatus;
import com.cashly.cashly_api.shared.dto.PageResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(OrderId id);
    List<Order> findAllWithFilters(LocalDate dateFrom, LocalDate dateTo,
            UUID customerId, java.util.Collection<String> statuses,
            java.util.Collection<UUID> productIds,
            java.util.Collection<UUID> categoryIds,
            java.util.Set<UUID> currentCategoryProductIds, String orderBy,
            String orderDir);
    PageResponse<Order> findPageWithFilters(LocalDate dateFrom, LocalDate dateTo,
            UUID customerId, java.util.Collection<String> statuses,
            java.util.Collection<UUID> productIds,
            java.util.Collection<UUID> categoryIds,
            java.util.Set<UUID> currentCategoryProductIds, String search,
            int page, int size, String orderBy, String orderDir);
    default List<Order> findAllWithFilters(LocalDate dateFrom, LocalDate dateTo,
            UUID customerId, java.util.Collection<String> statuses,
            UUID productId, UUID categoryId, String orderBy, String orderDir) {
        return findAllWithFilters(dateFrom, dateTo, customerId, statuses,
                productId == null ? null : java.util.List.of(productId),
                categoryId == null ? null : java.util.List.of(categoryId),
                java.util.Set.of(), orderBy, orderDir);
    }
    int getNextSequenceForYear(int year);
    void deleteById(OrderId id);
}
