package com.cashly.cashly_api.partners.customers.profile.infrastructure.persistence.repositories;

import com.cashly.cashly_api.partners.customers.profile.application.ports.in.CustomerBulkProfile;
import com.cashly.cashly_api.partners.customers.profile.infrastructure.persistence.entities.CustomerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface SpringDataCustomerRepository
        extends
            JpaRepository<CustomerEntity, UUID> {

    Optional<CustomerEntity> findByRif(String rif);

    boolean existsByRif(String rif);

    boolean existsByRifAndIdNot(String rif, UUID id);

    @Query("SELECT MAX(c.code) FROM CustomerEntity c")
    Optional<Long> findMaxCode();

    @Query("SELECT c.active FROM CustomerEntity c WHERE c.id = :id")
    Optional<Boolean> isActiveById(@Param("id") UUID id);

    @Query("""
            SELECT c FROM CustomerEntity c
            WHERE (:search IS NULL OR LOWER(c.legalName) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(c.rif) LIKE LOWER(CONCAT('%', :search, '%')))
            AND (:rif IS NULL OR LOWER(c.rif) LIKE LOWER(CONCAT('%', :rif, '%')))
            AND (:types IS NULL OR c.type IN :types)
            AND (:active IS NULL OR c.active = :active)
            AND (:states IS NULL OR EXISTS (
                SELECT 1 FROM CustomerAddressEntity ca WHERE ca.customerId = c.id AND ca.state IN :states
            ))
            AND (:municipalities IS NULL OR EXISTS (
                SELECT 1 FROM CustomerAddressEntity ca WHERE ca.customerId = c.id AND ca.municipality IN :municipalities
            ))
            AND (:postalCode IS NULL OR EXISTS (
                SELECT 1 FROM CustomerAddressEntity ca WHERE ca.customerId = c.id AND ca.postalCode = :postalCode
            ))
            AND (:hasActiveWarehouse IS NULL OR EXISTS (
                SELECT 1 FROM CustomerWarehouseAccessEntity cwa
                JOIN WarehouseEntity w ON w.id = cwa.warehouseId
                WHERE cwa.customerId = c.id AND w.active = true
            ))
            AND (:creditEnabled IS NULL
                OR (:creditEnabled = TRUE AND c.creditLimit > 0)
                OR (:creditEnabled = FALSE AND c.creditLimit <= 0))
            """)
    Page<CustomerEntity> findAllWithFilters(@Param("search") String search,
            @Param("rif") String rif,
            @Param("types") java.util.Collection<String> types,
            @Param("active") Boolean active,
            @Param("states") java.util.Collection<String> states,
            @Param("municipalities") java.util.Collection<String> municipalities,
            @Param("postalCode") String postalCode,
            @Param("hasActiveWarehouse") Boolean hasActiveWarehouse,
            @Param("creditEnabled") Boolean creditEnabled,
            Pageable pageable);

    @Query("""
            SELECT new com.cashly.cashly_api.partners.customers.profile.application.ports.in.CustomerBulkProfile(
                c.id, c.legalName, c.rif, c.active, c.creditDays, c.creditLimit)
            FROM CustomerEntity c
            WHERE c.id IN :ids
            """)
    List<CustomerBulkProfile> findBulkProfilesByIds(
            @Param("ids") Collection<UUID> ids);

    @Query("""
            SELECT c.id FROM CustomerEntity c WHERE c.id IN :ids AND (
              EXISTS (SELECT 1 FROM OrderEntity o WHERE o.customerId = c.id)
              OR EXISTS (SELECT 1 FROM InvoiceEntity i WHERE i.customerId = c.id)
              OR EXISTS (SELECT 1 FROM QuoteJpaEntity q WHERE q.customerId = c.id)
              OR EXISTS (SELECT 1 FROM PaymentEntity p WHERE p.customerId = c.id)
              OR EXISTS (SELECT 1 FROM ReturnEntity r WHERE r.customerId = c.id)
              OR EXISTS (SELECT 1 FROM CreditNoteEntity cn WHERE cn.customerId = c.id)
              OR EXISTS (SELECT 1 FROM DebitNoteEntity dn WHERE dn.customerId = c.id)
              OR EXISTS (SELECT 1 FROM BalanceTransactionEntity bt WHERE bt.customerId = c.id)
            )
            """)
    Set<UUID> findIdsWithAssociatedRecords(@Param("ids") Set<UUID> ids);
}
