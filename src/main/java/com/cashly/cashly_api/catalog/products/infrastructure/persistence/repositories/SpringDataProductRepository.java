package com.cashly.cashly_api.catalog.products.infrastructure.persistence.repositories;

import com.cashly.cashly_api.catalog.products.domain.valueobjects.ProductSummary;
import com.cashly.cashly_api.catalog.products.infrastructure.persistence.entities.ProductEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface SpringDataProductRepository
        extends
            JpaRepository<ProductEntity, UUID> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, UUID id);

    boolean existsByCategoryId(UUID categoryId);

    @Query("SELECT p.id FROM ProductEntity p WHERE p.categoryId = :categoryId")
    Set<UUID> findIdsByCategoryId(@Param("categoryId") UUID categoryId);

    @Query("""
            SELECT new com.cashly.cashly_api.catalog.products.domain.valueobjects.ProductSummary(
                p.id, p.code, p.name, p.sellByLot, p.lotType, p.unitsPerLot)
            FROM ProductEntity p
            WHERE p.id IN :ids
            """)
    java.util.List<ProductSummary> findSummariesByIds(
            @Param("ids") Collection<UUID> ids);

    @Query("""
            SELECT p FROM ProductEntity p
            WHERE (:search IS NULL
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:allCategories = TRUE OR p.categoryId IN :categoryIds)
            AND (:active IS NULL OR p.active = :active)
            AND (:composite IS NULL OR p.composite = :composite)
            """)
    Page<ProductEntity> findAllWithFilters(@Param("search") String search,
            @Param("allCategories") boolean allCategories,
            @Param("categoryIds") java.util.Collection<UUID> categoryIds,
            @Param("active") Boolean active,
            @Param("composite") Boolean composite, Pageable pageable);

    @Query(value = """
            SELECT p.* FROM products p
            WHERE (:search IS NULL
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:allCategories = TRUE OR p.category_id IN (:categoryIds))
            AND (:active IS NULL OR p.active = :active)
            AND (:composite IS NULL OR p.composite = :composite)
            AND EXISTS (
                SELECT 1 FROM warehouse_stock ws
                WHERE ws.product_id = p.id
                  AND ws.minimum_stock > 0
                  AND ws.quantity <= ws.minimum_stock
            )
            """, countQuery = """
            SELECT COUNT(*) FROM products p
            WHERE (:search IS NULL
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:allCategories = TRUE OR p.category_id IN (:categoryIds))
            AND (:active IS NULL OR p.active = :active)
            AND (:composite IS NULL OR p.composite = :composite)
            AND EXISTS (
                SELECT 1 FROM warehouse_stock ws
                WHERE ws.product_id = p.id
                  AND ws.minimum_stock > 0
                  AND ws.quantity <= ws.minimum_stock
            )
            """, nativeQuery = true)
    Page<ProductEntity> findAllLowStock(@Param("search") String search,
            @Param("allCategories") boolean allCategories,
            @Param("categoryIds") java.util.Collection<UUID> categoryIds,
            @Param("active") Boolean active,
            @Param("composite") Boolean composite, Pageable pageable);

    @Query("""
            SELECT DISTINCT p FROM ProductEntity p
            LEFT JOIN FETCH p.components
            WHERE p.id = :id
            """)
    Optional<ProductEntity> findWithComponentsById(@Param("id") UUID id);

    @Modifying
    @Query("DELETE FROM ProductComponentEntity pc WHERE pc.componentProductId = :productId")
    void deleteByComponentProductId(@Param("productId") UUID productId);

    @Query(value = "SELECT DISTINCT BIN_TO_UUID(component_product_id) FROM product_components WHERE component_product_id IN :ids", nativeQuery = true)
    Set<UUID> findProductIdsWithComponentReferences(
            @Param("ids") Collection<UUID> ids);

    @Query("""
            SELECT p FROM ProductEntity p
            WHERE p.active = true
            AND (:search IS NULL
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:categoryId IS NULL OR p.categoryId = :categoryId)
            AND (:composite IS NULL OR p.composite = :composite)
            """)
    Page<ProductEntity> findAllForOrder(@Param("search") String search,
            @Param("categoryId") UUID categoryId,
            @Param("composite") Boolean composite, Pageable pageable);

    @Query("""
            SELECT p FROM ProductEntity p
            WHERE p.active = true
            AND (:search IS NULL
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:categoryId IS NULL OR p.categoryId = :categoryId)
            AND (:composite IS NULL OR p.composite = :composite)
            AND p.id IN :productIds
            """)
    Page<ProductEntity> findAllForOrderWithStock(@Param("search") String search,
            @Param("categoryId") UUID categoryId,
            @Param("composite") Boolean composite,
            @Param("productIds") Collection<UUID> productIds,
            Pageable pageable);

    @Query("""
            SELECT p FROM ProductEntity p
            WHERE p.active = true
            AND (:search IS NULL
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:categoryId IS NULL OR p.categoryId = :categoryId)
            AND (:composite IS NULL OR p.composite = :composite)
            AND p.id NOT IN :productIds
            """)
    Page<ProductEntity> findAllForOrderWithoutStock(
            @Param("search") String search,
            @Param("categoryId") UUID categoryId,
            @Param("composite") Boolean composite,
            @Param("productIds") Collection<UUID> productIds,
            Pageable pageable);
}
