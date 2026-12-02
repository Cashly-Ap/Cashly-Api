package com.cashly.cashly_api.partners.suppliers.infrastructure.persistence.repositories;

import com.cashly.cashly_api.partners.suppliers.infrastructure.persistence.entities.SupplierEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataSupplierRepository
        extends
            JpaRepository<SupplierEntity, UUID> {

    @Query("SELECT MAX(s.code) FROM SupplierEntity s")
    Optional<Long> findMaxCode();

    @Query("""
            SELECT s FROM SupplierEntity s
            WHERE (:search IS NULL OR LOWER(s.legalName) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(s.rif) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:types IS NULL OR s.type IN :types)
            AND (:active IS NULL OR s.active = :active)
            AND (:states IS NULL OR EXISTS (
                SELECT 1 FROM SupplierAddressEntity sa WHERE sa.supplierId = s.id AND sa.state IN :states
            ))
            AND (:municipalities IS NULL OR EXISTS (
                SELECT 1 FROM SupplierAddressEntity sa WHERE sa.supplierId = s.id AND sa.municipality IN :municipalities
            ))
            """)
    Page<SupplierEntity> findAllWithFilters(@Param("search") String search,
            @Param("types") java.util.Collection<String> types,
            @Param("active") Boolean active,
            @Param("states") java.util.Collection<String> states,
            @Param("municipalities") java.util.Collection<String> municipalities,
            Pageable pageable);
}
