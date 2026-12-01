package com.cashly.cashly_api.finance.treasury.payables.application.ports.out.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AccountsPayableRow(UUID supplierId, String supplierName,
        String rif, BigDecimal creditLimit, BigDecimal totalDebt,
        BigDecimal availableCredit, BigDecimal age0_30, BigDecimal age31_60,
        BigDecimal age61_90, BigDecimal age91_120, BigDecimal age120Plus,
        LocalDate oldestDueDate) {
}
