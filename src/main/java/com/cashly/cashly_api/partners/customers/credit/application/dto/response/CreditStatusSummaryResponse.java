package com.cashly.cashly_api.partners.customers.credit.application.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CreditStatusSummaryResponse(UUID customerId,
        BigDecimal creditLimit, BigDecimal customerBalance,
        BigDecimal availableCredit, boolean hasOverdue,
        boolean canCreateCreditInvoice) {
}
