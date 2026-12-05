package com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.repositories;

import com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.persistence.projections.StockReportProjection;

import com.cashly.cashly_api.inventory.warehouses.stock.infrastructure.persistence.entities.WarehouseStockEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface StockReportJpaRepository
        extends
            JpaRepository<WarehouseStockEntity, UUID> {

    @Query(value = """
            SELECT
              w.name as warehouseName,
              p.name as productName,
              p.code as sku,
              c.name as categoryName,
              ws.quantity as quantity,
              ws.minimum_stock as minimumStock,
              p.base_unit as baseUnit
            FROM warehouse_stock ws
            JOIN products p ON p.id = ws.product_id
            JOIN categories c ON c.id = p.category_id
            JOIN warehouses w ON w.id = ws.warehouse_id
            WHERE (:allWarehouses = TRUE OR BIN_TO_UUID(ws.warehouse_id) IN (:warehouseIds))
              AND (:categoryId IS NULL OR BIN_TO_UUID(p.category_id) = :categoryId)
              AND (:withStock IS NULL OR (:withStock = TRUE AND ws.quantity > 0) OR (:withStock = FALSE AND ws.quantity = 0))
              AND (:lowStock IS NULL OR :lowStock = FALSE OR (:lowStock = TRUE AND ws.minimum_stock > 0 AND ws.quantity <= ws.minimum_stock))
            ORDER BY w.name, p.name
            """, nativeQuery = true)
    List<StockReportProjection> findAllForPdf(
            @Param("allWarehouses") boolean allWarehouses,
            @Param("warehouseIds") List<String> warehouseIds,
            @Param("categoryId") String categoryId,
            @Param("withStock") Boolean withStock,
            @Param("lowStock") Boolean lowStock);
}
