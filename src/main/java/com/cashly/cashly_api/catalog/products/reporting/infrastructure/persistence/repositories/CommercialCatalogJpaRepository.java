package com.cashly.cashly_api.catalog.products.reporting.infrastructure.persistence.repositories;

import com.cashly.cashly_api.catalog.products.reporting.infrastructure.persistence.projections.CommercialCatalogProjection;
import com.cashly.cashly_api.catalog.products.infrastructure.persistence.entities.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CommercialCatalogJpaRepository
        extends
            JpaRepository<ProductEntity, UUID> {

    @Query(value = """
            SELECT
              BIN_TO_UUID(p.id) AS productId,
              p.name AS productName,
              p.code AS sku,
              p.description AS description,
              p.photo AS photo,
              BIN_TO_UUID(c.id) AS categoryId,
              c.name AS categoryName,
              pp.price AS price,
              pt.name AS priceTypeName,
              p.tax_rate AS taxRate,
              COALESCE(SUM(ws.quantity), 0) AS stock,
              p.base_unit AS baseUnit
            FROM products p
            JOIN categories c ON c.id = p.category_id
            LEFT JOIN product_prices pp ON pp.product_id = p.id
              AND pp.price_type_id = UNHEX(REPLACE(:priceTypeId, '-', ''))
            LEFT JOIN price_types pt ON pt.id = pp.price_type_id
            LEFT JOIN warehouse_stock ws ON ws.product_id = p.id
              AND (:allWarehouses = TRUE OR BIN_TO_UUID(ws.warehouse_id) IN (:warehouseIds))
            WHERE (:active IS NULL OR p.active = :active)
              AND (:search IS NULL OR p.name LIKE CONCAT('%', :search, '%'))
              AND (:allCategories = TRUE OR BIN_TO_UUID(p.category_id) IN (:categoryIds))
            GROUP BY p.id, p.name, p.code, p.description, p.photo, c.id,
                     c.name, pp.price, pt.name, p.tax_rate, p.base_unit
            ORDER BY c.name ASC, p.name ASC
            """, nativeQuery = true)
    List<CommercialCatalogProjection> findCommercialCatalog(
            @Param("search") String search,
            @Param("allCategories") boolean allCategories,
            @Param("categoryIds") List<String> categoryIds,
            @Param("allWarehouses") boolean allWarehouses,
            @Param("warehouseIds") List<String> warehouseIds,
            @Param("priceTypeId") String priceTypeId,
            @Param("active") Boolean active);
}
