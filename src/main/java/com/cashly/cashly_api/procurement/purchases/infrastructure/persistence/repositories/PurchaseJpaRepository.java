package com.cashly.cashly_api.procurement.purchases.infrastructure.persistence.repositories;

import com.cashly.cashly_api.procurement.purchases.infrastructure.persistence.entities.PurchaseEntity;
import com.cashly.cashly_api.procurement.purchases.infrastructure.persistence.entities.PurchaseLineEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Collection;
import java.util.Set;

public interface PurchaseJpaRepository
        extends
            JpaRepository<PurchaseEntity, UUID> {

    @Query("""
            SELECT DISTINCT p FROM PurchaseEntity p
            LEFT JOIN FETCH p.lines
            WHERE p.id = :id
            """)
    Optional<PurchaseEntity> findWithLinesById(@Param("id") UUID id);

    @Query("""
            SELECT DISTINCT l FROM PurchaseLineEntity l
            LEFT JOIN FETCH l.allocations
            WHERE l.purchase.id = :purchaseId
            """)
    List<PurchaseLineEntity> findWithAllocationsForPurchase(
            @Param("purchaseId") UUID purchaseId);

    @Query("""
            SELECT DISTINCT p FROM PurchaseEntity p
            LEFT JOIN FETCH p.lines l
            WHERE (:dateFrom IS NULL OR p.createdAt >= :dateFrom)
            AND (:dateTo IS NULL OR p.createdAt <= :dateTo)
            AND (:supplierId IS NULL OR p.supplierId = :supplierId)
            AND p.status IN :statuses
            AND (:productIds IS NULL OR EXISTS (
                SELECT 1 FROM PurchaseLineEntity pl WHERE pl.purchase = p AND pl.productId IN :productIds
            ))
            AND (:categoryIds IS NULL OR EXISTS (
                SELECT 1 FROM PurchaseLineEntity pl2 WHERE pl2.purchase = p AND pl2.productId IN (
                    SELECT pr.id FROM com.cashly.cashly_api.catalog.products.infrastructure.persistence.entities.ProductEntity pr WHERE pr.categoryId IN :categoryIds
                )
            ))
            """)
    List<PurchaseEntity> findAllWithFilters(
            @Param("dateFrom") LocalDateTime dateFrom,
            @Param("dateTo") LocalDateTime dateTo,
            @Param("supplierId") UUID supplierId,
            @Param("statuses") Collection<String> statuses,
            @Param("productIds") Collection<UUID> productIds,
            @Param("categoryIds") Collection<UUID> categoryIds);

    @Query(value = """
            SELECT p FROM PurchaseEntity p
            WHERE (:dateFrom IS NULL OR p.createdAt >= :dateFrom)
            AND (:dateTo IS NULL OR p.createdAt <= :dateTo)
            AND (:supplierId IS NULL OR p.supplierId = :supplierId)
            AND p.status IN :statuses
            AND (:productIds IS NULL OR EXISTS (
                SELECT 1 FROM PurchaseLineEntity pl WHERE pl.purchase = p AND pl.productId IN :productIds
            ))
            AND (:categoryIds IS NULL OR EXISTS (
                SELECT 1 FROM PurchaseLineEntity pl2 WHERE pl2.purchase = p AND pl2.productId IN (
                    SELECT pr.id FROM com.cashly.cashly_api.catalog.products.infrastructure.persistence.entities.ProductEntity pr WHERE pr.categoryId IN :categoryIds
                )
            ))
            AND (:search IS NULL OR :search = '' OR LOWER(p.purchaseNumber) LIKE :search
                OR LOWER(p.supplierName) LIKE :search)
            """, countQuery = """
            SELECT COUNT(p) FROM PurchaseEntity p
            WHERE (:dateFrom IS NULL OR p.createdAt >= :dateFrom)
            AND (:dateTo IS NULL OR p.createdAt <= :dateTo)
            AND (:supplierId IS NULL OR p.supplierId = :supplierId)
            AND p.status IN :statuses
            AND (:productIds IS NULL OR EXISTS (
                SELECT 1 FROM PurchaseLineEntity pl WHERE pl.purchase = p AND pl.productId IN :productIds
            ))
            AND (:categoryIds IS NULL OR EXISTS (
                SELECT 1 FROM PurchaseLineEntity pl2 WHERE pl2.purchase = p AND pl2.productId IN (
                    SELECT pr.id FROM com.cashly.cashly_api.catalog.products.infrastructure.persistence.entities.ProductEntity pr WHERE pr.categoryId IN :categoryIds
                )
            ))
            AND (:search IS NULL OR :search = '' OR LOWER(p.purchaseNumber) LIKE :search
                OR LOWER(p.supplierName) LIKE :search)
            """)
    Page<PurchaseEntity> findPageWithFilters(
            @Param("dateFrom") LocalDateTime dateFrom,
            @Param("dateTo") LocalDateTime dateTo,
            @Param("supplierId") UUID supplierId,
            @Param("statuses") Collection<String> statuses,
            @Param("search") String search,
            @Param("productIds") Collection<UUID> productIds,
            @Param("categoryIds") Collection<UUID> categoryIds, Pageable pageable);

    @Query("""
            SELECT DISTINCT p FROM PurchaseEntity p
            LEFT JOIN FETCH p.lines
            WHERE p.id IN :ids
            """)
    List<PurchaseEntity> findAllWithLinesByIds(
            @Param("ids") Collection<UUID> ids);

    boolean existsBySupplierId(UUID supplierId);

    @Query("SELECT DISTINCT p.supplierId FROM PurchaseEntity p WHERE p.supplierId IN :supplierIds")
    Set<UUID> findSupplierIdsWithPurchases(
            @Param("supplierIds") Collection<UUID> supplierIds);
}
