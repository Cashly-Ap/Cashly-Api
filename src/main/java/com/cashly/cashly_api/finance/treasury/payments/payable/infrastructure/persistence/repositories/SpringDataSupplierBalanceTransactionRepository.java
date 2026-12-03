package com.cashly.cashly_api.finance.treasury.payments.payable.infrastructure.persistence.repositories;

import com.cashly.cashly_api.finance.treasury.payments.payable.infrastructure.persistence.entities.SupplierBalanceTransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;
import java.util.Collection;

public interface SpringDataSupplierBalanceTransactionRepository
        extends JpaRepository<SupplierBalanceTransactionEntity, UUID> {

    Page<SupplierBalanceTransactionEntity> findBySupplierIdOrderByCreatedAtDesc(
            UUID supplierId, Pageable pageable);

    @Query("SELECT t FROM SupplierBalanceTransactionEntity t WHERE t.supplierId = :supplierId AND t.type = :type ORDER BY t.createdAt DESC")
    Page<SupplierBalanceTransactionEntity> findBySupplierIdAndType(
            @Param("supplierId") UUID supplierId, @Param("type") String type,
            Pageable pageable);

    @Query("SELECT t FROM SupplierBalanceTransactionEntity t WHERE t.supplierId = :supplierId AND t.type IN :types ORDER BY t.createdAt DESC")
    Page<SupplierBalanceTransactionEntity> findBySupplierIdAndTypeIn(
            @Param("supplierId") UUID supplierId,
            @Param("types") Collection<String> types, Pageable pageable);
}
