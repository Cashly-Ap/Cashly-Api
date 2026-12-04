package com.cashly.cashly_api.sales.invoices.invoices.infrastructure.integration;

import com.cashly.cashly_api.partners.customers.profile.application.ports.in.CustomerBulkProfile;
import com.cashly.cashly_api.partners.customers.profile.application.ports.in.CustomerBulkProfileQuery;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.BulkInvoiceCustomerGateway;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class LocalBulkInvoiceCustomerGateway
        implements
            BulkInvoiceCustomerGateway {

    private final CustomerBulkProfileQuery customers;

    public LocalBulkInvoiceCustomerGateway(
            CustomerBulkProfileQuery customers) {
        this.customers = customers;
    }

    @Override
    public Map<UUID, CustomerTerms> findByIds(Collection<UUID> customerIds) {
        return customers.findByIds(customerIds).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,
                        entry -> toTerms(entry.getValue())));
    }

    private static CustomerTerms toTerms(CustomerBulkProfile customer) {
        return new CustomerTerms(customer.id(), customer.legalName(),
                customer.rif(), customer.active(), customer.creditDays(),
                customer.creditLimit());
    }
}
