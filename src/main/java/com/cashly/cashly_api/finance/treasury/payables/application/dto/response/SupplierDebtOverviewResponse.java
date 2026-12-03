package com.cashly.cashly_api.finance.treasury.payables.application.dto.response;

import com.cashly.cashly_api.finance.treasury.payments.payable.application.ports.in.SupplierBalanceQuery;
import com.cashly.cashly_api.shared.dto.PageResponse;

public record SupplierDebtOverviewResponse(
        SupplierDebtSummaryResponse summary,
        PageResponse<SupplierPurchaseDebtResponse> purchases,
        SupplierBalanceQuery.BalanceSummary balance,
        PageResponse<SupplierBalanceQuery.TransactionView> transactions) {
}
