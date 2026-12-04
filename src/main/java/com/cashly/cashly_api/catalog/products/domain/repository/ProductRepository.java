package com.cashly.cashly_api.catalog.products.domain.repository;

import com.cashly.cashly_api.catalog.products.domain.entity.Product;
import com.cashly.cashly_api.catalog.products.domain.valueobjects.ProductSummary;
import com.cashly.cashly_api.shared.dto.PageResponse;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ProductRepository {
    Product save(Product product);
    Optional<Product> findById(UUID id);
    List<ProductSummary> findSummariesByIds(Collection<UUID> ids);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, UUID id);
    boolean existsByCategoryId(UUID categoryId);
    PageResponse<Product> findAllLowStock(String search,
            java.util.List<UUID> categoryIds,
            Boolean active, Boolean composite, int page, int size,
            String orderBy, String orderDir);

    PageResponse<Product> findAllWithFilters(String search,
            java.util.List<UUID> categoryIds,
            Boolean active, Boolean composite, int page, int size,
            String orderBy, String orderDir);
    PageResponse<Product> findAllForOrder(String search, UUID categoryId,
            Boolean composite, Boolean withStock, Set<UUID> allowedWarehouseIds,
            int page, int size);
    void delete(UUID id);
    void deleteComponentReferencesByProductId(UUID productId);
    Set<UUID> findIdsWithReferences(Set<UUID> ids);
    Set<UUID> findIdsByCategoryId(UUID categoryId);
    String generateNextCode();
}
