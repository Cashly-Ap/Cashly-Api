package com.cashly.cashly_api.sales.invoices.invoices.application.ports.out;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface BulkInvoiceCustomerGateway {
    Map<UUID, CustomerTerms> findByIds(Collection<UUID> customerIds);

    record CustomerTerms(UUID id, String name, String rif, boolean active,
            int creditDays, BigDecimal creditLimit) {
    }
}
