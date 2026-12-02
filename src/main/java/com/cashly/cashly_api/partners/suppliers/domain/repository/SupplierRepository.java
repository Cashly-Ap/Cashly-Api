package com.cashly.cashly_api.partners.suppliers.domain.repository;

import com.cashly.cashly_api.partners.suppliers.domain.entity.Supplier;
import com.cashly.cashly_api.partners.suppliers.domain.valueobjects.SupplierId;
import com.cashly.cashly_api.shared.dto.PageResponse;

import java.util.List;
import java.util.Collection;
import java.util.Optional;

public interface SupplierRepository {
    Supplier save(Supplier supplier);
    Optional<Supplier> findById(SupplierId id);
    List<Supplier> findAllById(Collection<SupplierId> ids);
    List<Supplier> findAll();
    PageResponse<Supplier> findAllWithFilters(String search,
            java.util.Collection<String> types, Boolean active,
            java.util.Collection<String> states,
            java.util.Collection<String> municipalities, int page, int size,
            String orderBy, String orderDir);
    void delete(SupplierId id);
    boolean existsById(SupplierId id);
    long getNextCode();
}
