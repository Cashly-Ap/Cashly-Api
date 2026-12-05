package com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.repositories;

import com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.projections.CatalogReportProjection;
import com.cashly.cashly_api.inventory.warehouses.stock.infrastructure.persistence.entities.WarehouseStockEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CatalogReportJpaRepository
        extends
            JpaRepository<WarehouseStockEntity, UUID> {

    @Query(value = """
            SELECT
              BIN_TO_UUID(p.id) AS productId,
              p.name AS productName,
              p.code AS sku,
              BIN_TO_UUID(c.id) AS categoryId,
              c.name AS categoryName,
              p.composite AS composite,
              COALESCE(SUM(ws.quantity), 0) AS quantity,
              COALESCE(SUM(ws.minimum_stock), 0) AS minimumStock,
              p.active AS active,
              p.base_unit AS baseUnit
            FROM products p
            JOIN categories c ON c.id = p.category_id
            LEFT JOIN warehouse_stock ws ON ws.product_id = p.id
              AND (:allWarehouses = TRUE OR BIN_TO_UUID(ws.warehouse_id) IN (:warehouseIds))
            WHERE (:search IS NULL OR p.name LIKE CONCAT('%', :search, '%'))
              AND (:allCategories = TRUE OR BIN_TO_UUID(p.category_id) IN (:categoryIds))
              AND (:composite IS NULL OR p.composite = :composite)
            GROUP BY p.id, p.name, p.code, c.id, c.name, p.composite, p.active,
                     p.base_unit
            HAVING (:withStock IS NULL
                OR (:withStock = TRUE AND COALESCE(SUM(ws.quantity), 0) > 0)
                OR (:withStock = FALSE AND COALESCE(SUM(ws.quantity), 0) = 0))
              AND (:lowStock IS NULL OR :lowStock = FALSE
                OR (:lowStock = TRUE AND COALESCE(SUM(ws.minimum_stock), 0) > 0
                    AND COALESCE(SUM(ws.quantity), 0) <= COALESCE(SUM(ws.minimum_stock), 0)))
            ORDER BY c.name ASC, p.name ASC
            """, countQuery = """
            SELECT COUNT(*) FROM (
              SELECT p.id
              FROM products p
              JOIN categories c ON c.id = p.category_id
              LEFT JOIN warehouse_stock ws ON ws.product_id = p.id
                AND (:allWarehouses = TRUE OR BIN_TO_UUID(ws.warehouse_id) IN (:warehouseIds))
              WHERE (:search IS NULL OR p.name LIKE CONCAT('%', :search, '%'))
                AND (:allCategories = TRUE OR BIN_TO_UUID(p.category_id) IN (:categoryIds))
                AND (:composite IS NULL OR p.composite = :composite)
              GROUP BY p.id, p.name, p.code, c.id, c.name, p.composite, p.active,
                       p.base_unit
              HAVING (:withStock IS NULL
                  OR (:withStock = TRUE AND COALESCE(SUM(ws.quantity), 0) > 0)
                  OR (:withStock = FALSE AND COALESCE(SUM(ws.quantity), 0) = 0))
                AND (:lowStock IS NULL OR :lowStock = FALSE
                  OR (:lowStock = TRUE AND COALESCE(SUM(ws.minimum_stock), 0) > 0
                      AND COALESCE(SUM(ws.quantity), 0) <= COALESCE(SUM(ws.minimum_stock), 0)))
            ) t
            """, nativeQuery = true)
    Page<CatalogReportProjection> findCatalog(@Param("search") String search,
            @Param("allCategories") boolean allCategories,
            @Param("categoryIds") List<String> categoryIds,
            @Param("allWarehouses") boolean allWarehouses,
            @Param("warehouseIds") List<String> warehouseIds,
            @Param("composite") Boolean composite,
            @Param("withStock") Boolean withStock,
            @Param("lowStock") Boolean lowStock, Pageable pageable);
}
