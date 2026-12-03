package com.cashly.cashly_api.inventory.warehouses.management.infrastructure.persistence.repositories;

import com.cashly.cashly_api.inventory.warehouses.management.infrastructure.persistence.entities.WarehouseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface SpringDataWarehouseRepository
        extends
            JpaRepository<WarehouseEntity, UUID> {

    interface WarehouseOptionProjection {
        UUID getId();

        String getName();
    }

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, UUID id);

    @Query("""
            SELECT w FROM WarehouseEntity w
            WHERE (:search IS NULL OR LOWER(w.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(w.code) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:active IS NULL OR w.active = :active)
            """)
    Page<WarehouseEntity> findAllWithFilters(@Param("search") String search,
            @Param("active") Boolean active, Pageable pageable);

    @Query("""
            SELECT w.id AS id, w.name AS name FROM WarehouseEntity w
            WHERE (:active IS NULL OR w.active = :active)
            ORDER BY w.name ASC
            """)
    List<WarehouseOptionProjection> findOptions(
            @Param("active") Boolean active);

    @Query(value = """
            SELECT BIN_TO_UUID(ws.warehouse_id) FROM warehouse_stock ws
            WHERE ws.warehouse_id IN :ids AND ws.quantity > 0
            """, nativeQuery = true)
    Set<UUID> findIdsWithActiveStock(@Param("ids") Set<UUID> ids);
}
