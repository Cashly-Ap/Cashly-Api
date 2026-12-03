package com.cashly.cashly_api.finance.treasury.receivables.application.dto.response;

import com.cashly.cashly_api.partners.customers.balance.application.ports.in.CustomerBalanceQuery;
import com.cashly.cashly_api.shared.dto.PageResponse;

public record CustomerDebtOverviewResponse(
        CustomerDebtSummaryResponse summary,
        PageResponse<CustomerInvoiceDebtResponse> invoices,
        CustomerBalanceQuery.BalanceSummary balance,
        PageResponse<CustomerBalanceQuery.TransactionView> transactions) {
}
