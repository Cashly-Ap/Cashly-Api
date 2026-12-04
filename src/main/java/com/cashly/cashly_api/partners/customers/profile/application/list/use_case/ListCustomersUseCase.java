package com.cashly.cashly_api.partners.customers.profile.application.list.use_case;

import com.cashly.cashly_api.partners.customers.profile.application.dto.response.CustomerListResponse;
import com.cashly.cashly_api.partners.customers.profile.application.mappers.CustomerMapper;
import com.cashly.cashly_api.partners.customers.profile.domain.entity.Customer;
import com.cashly.cashly_api.partners.customers.profile.domain.repository.CustomerRepository;
import com.cashly.cashly_api.partners.customers.profile.domain.valueobjects.PaymentType;
import com.cashly.cashly_api.shared.dto.PageResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import com.cashly.cashly_api.shared.domain.valueobjects.DocumentAction;
import com.cashly.cashly_api.shared.dto.PageResponses;

public class ListCustomersUseCase {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public ListCustomersUseCase(CustomerRepository customerRepository,
            CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerListResponse> execute(String search, String rif,
            java.util.List<String> types, Boolean active,
            java.util.List<String> states,
            java.util.List<String> municipalities, String postalCode,
            Boolean hasActiveWarehouse, PaymentType paymentType, int page,
            int size, String orderBy, String orderDir) {
        Boolean effectiveActive = active != null ? active : true;
        PageResponse<Customer> customerPage = customerRepository
                .findAllWithFilters(search, rif, types, effectiveActive,
                        states, municipalities, postalCode, hasActiveWarehouse,
                        paymentType, page, size, orderBy, orderDir);

        Set<UUID> idsWithRecords = customerRepository
                .findIdsWithAssociatedRecords(customerPage.content().stream()
                        .map(c -> c.getId().getValue())
                        .collect(Collectors.toSet()));

        List<CustomerListResponse> content = customerPage.content().stream()
                .map(c -> customerMapper.toListResponse(c,
                        !idsWithRecords.contains(c.getId().getValue())))
                .toList();

        return new PageResponse<>(content, customerPage.totalElements(),
                customerPage.totalPages(), customerPage.size(),
                customerPage.number(), customerPage.first(),
                customerPage.last(), customerPage.empty());
    }
    public PageResponse<CustomerListResponse> execute(String search, String rif,
            java.util.List<String> types, Boolean active,
            java.util.List<String> states,
            java.util.List<String> municipalities, String postalCode,
            Boolean hasActiveWarehouse, int page, int size, String orderBy,
            String orderDir) {
        return execute(search, rif, types, active, states, municipalities,
                postalCode, hasActiveWarehouse, null, page, size, orderBy,
                orderDir);
    }

    public PageResponse<CustomerListResponse> execute(String search, String rif,
            java.util.List<String> types, Boolean active,
            java.util.List<String> states,
            java.util.List<String> municipalities, String postalCode,
            Boolean hasActiveWarehouse, int page, int size, String orderBy,
            String orderDir, DocumentAction action) {
        return execute(search, rif, types, active, states, municipalities,
                postalCode, hasActiveWarehouse, null, page, size, orderBy,
                orderDir, action);
    }

    public PageResponse<CustomerListResponse> execute(String search, String rif,
            java.util.List<String> types, Boolean active,
            java.util.List<String> states,
            java.util.List<String> municipalities, String postalCode,
            Boolean hasActiveWarehouse, PaymentType paymentType, int page,
            int size, String orderBy, String orderDir, DocumentAction action) {
        if (action != DocumentAction.DELETE) {
            return execute(search, rif, types, active, states, municipalities,
                    postalCode, hasActiveWarehouse, paymentType, page, size,
                    orderBy, orderDir);
        }
        var all = execute(search, rif, types, active, states, municipalities,
                postalCode, hasActiveWarehouse, paymentType, 0,
                Integer.MAX_VALUE, orderBy, orderDir);
        return PageResponses.filterAndPage(all.content(),
                CustomerListResponse::deletable, page, size);
    }
}
