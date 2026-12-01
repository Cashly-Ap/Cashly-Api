package com.cashly.cashly_api.finance.treasury.payables.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PayablesSummaryResponse(BigDecimal totalDebt,
        long totalSuppliersWithDebt, long totalPurchasesWithDebt,
        BigDecimal totalPendingValidationAmount,
        BigDecimal totalSupplierBalance, LocalDateTime calculatedAt,
        BigDecimal overdueDebt, long overduePurchasesCount,
        long overdueSuppliersCount, BigDecimal currentDebt,
        long currentPurchasesCount, long currentSuppliersCount) {

    public PayablesSummaryResponse(BigDecimal totalDebt,
            long totalSuppliersWithDebt, long totalPurchasesWithDebt,
            BigDecimal totalPendingValidationAmount,
            BigDecimal totalSupplierBalance, LocalDateTime calculatedAt) {
        this(totalDebt, totalSuppliersWithDebt, totalPurchasesWithDebt,
                totalPendingValidationAmount, totalSupplierBalance,
                calculatedAt, BigDecimal.ZERO, 0L, 0L, BigDecimal.ZERO, 0L,
                0L);
    }
}
