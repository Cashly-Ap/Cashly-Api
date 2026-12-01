package com.cashly.cashly_api.finance.treasury.receivables.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReceivablesSummaryResponse(BigDecimal totalDebt,
        long totalCustomersWithDebt, long totalInvoicesWithDebt,
        BigDecimal totalPendingValidationAmount,
        BigDecimal totalCustomerBalance, LocalDateTime calculatedAt,
        BigDecimal overdueDebt, long overdueInvoicesCount,
        long overdueCustomersCount, BigDecimal currentDebt,
        long currentInvoicesCount, long currentCustomersCount) {

    public ReceivablesSummaryResponse(BigDecimal totalDebt,
            long totalCustomersWithDebt, long totalInvoicesWithDebt,
            BigDecimal totalPendingValidationAmount,
            BigDecimal totalCustomerBalance, LocalDateTime calculatedAt) {
        this(totalDebt, totalCustomersWithDebt, totalInvoicesWithDebt,
                totalPendingValidationAmount, totalCustomerBalance,
                calculatedAt, BigDecimal.ZERO, 0L, 0L, BigDecimal.ZERO, 0L,
                0L);
    }

    public static ReceivablesSummaryResponse empty() {
        return new ReceivablesSummaryResponse(BigDecimal.ZERO, 0L, 0L,
                BigDecimal.ZERO, BigDecimal.ZERO, LocalDateTime.now(),
                BigDecimal.ZERO, 0L, 0L, BigDecimal.ZERO, 0L, 0L);
    }
}
