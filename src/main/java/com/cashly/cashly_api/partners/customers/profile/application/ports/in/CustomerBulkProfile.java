package com.cashly.cashly_api.partners.customers.profile.application.ports.in;

import java.math.BigDecimal;
import java.util.UUID;

public record CustomerBulkProfile(UUID id, String legalName, String rif,
        boolean active, int creditDays, BigDecimal creditLimit) {
}
