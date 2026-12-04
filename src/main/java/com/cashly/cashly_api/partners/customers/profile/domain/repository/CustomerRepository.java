package com.cashly.cashly_api.partners.customers.profile.domain.repository;

import com.cashly.cashly_api.partners.customers.profile.domain.entity.Customer;
import com.cashly.cashly_api.partners.customers.profile.domain.valueobjects.CustomerId;
import com.cashly.cashly_api.partners.customers.profile.domain.valueobjects.PaymentType;
import com.cashly.cashly_api.partners.customers.profile.domain.valueobjects.Rif;
import com.cashly.cashly_api.shared.dto.PageResponse;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface CustomerRepository {
    Customer save(Customer customer);
    Optional<Customer> findById(CustomerId id);
    Optional<Customer> findByRif(Rif rif);
    boolean existsByRif(Rif rif);
    boolean existsByRifAndIdNot(Rif rif, CustomerId id);
    List<Customer> findAll();
    boolean hasAssociatedRecords(CustomerId id);
    Set<UUID> findIdsWithAssociatedRecords(Set<UUID> ids);
    PageResponse<Customer> findAllWithFilters(String search, String rif,
            java.util.Collection<String> types, Boolean active,
            java.util.Collection<String> states,
            java.util.Collection<String> municipalities, String postalCode,
            Boolean hasActiveWarehouse, PaymentType paymentType, int page,
            int size, String orderBy, String orderDir);

    default PageResponse<Customer> findAllWithFilters(String search,
            String rif, java.util.Collection<String> types, Boolean active,
            java.util.Collection<String> states,
            java.util.Collection<String> municipalities, String postalCode,
            Boolean hasActiveWarehouse, int page, int size, String orderBy,
            String orderDir) {
        return findAllWithFilters(search, rif, types, active, states,
                municipalities, postalCode, hasActiveWarehouse, null, page,
                size, orderBy, orderDir);
    }

    void delete(CustomerId id);
    boolean existsById(CustomerId id);
    boolean isActive(CustomerId id);
    long getNextCode();
}
