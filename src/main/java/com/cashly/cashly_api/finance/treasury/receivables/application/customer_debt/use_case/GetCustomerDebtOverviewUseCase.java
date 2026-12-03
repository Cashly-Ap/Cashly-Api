package com.cashly.cashly_api.finance.treasury.receivables.application.customer_debt.use_case;

import com.cashly.cashly_api.finance.treasury.receivables.application.dto.response.CustomerDebtOverviewResponse;
import com.cashly.cashly_api.finance.treasury.receivables.application.customer_invoices.use_case.GetCustomerInvoicesUseCase;
import com.cashly.cashly_api.partners.customers.balance.application.ports.in.CustomerBalanceQuery;
import com.cashly.cashly_api.shared.dto.PageResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.List;

public class GetCustomerDebtOverviewUseCase {

    private final GetCustomerDebtUseCase customerDebt;
    private final GetCustomerInvoicesUseCase customerInvoices;
    private final CustomerBalanceQuery customerBalance;

    public GetCustomerDebtOverviewUseCase(GetCustomerDebtUseCase customerDebt,
            GetCustomerInvoicesUseCase customerInvoices,
            CustomerBalanceQuery customerBalance) {
        this.customerDebt = customerDebt;
        this.customerInvoices = customerInvoices;
        this.customerBalance = customerBalance;
    }

    @Transactional(readOnly = true)
    public CustomerDebtOverviewResponse execute(UUID customerId,
            int invoicePage, int invoiceSize, int transactionPage,
            int transactionSize, String transactionType) {
        CustomerBalanceQuery.TransactionPage transactions = customerBalance
                .getTransactions(customerId, transactionPage, transactionSize,
                        transactionType == null ? List.of()
                                : List.of(transactionType));
        return new CustomerDebtOverviewResponse(
                customerDebt.execute(customerId),
                customerInvoices.execute(customerId, null, null, null, null,
                        null, null, null, invoicePage, invoiceSize),
                customerBalance.getBalance(customerId),
                new PageResponse<>(transactions.content(),
                        transactions.totalElements(),
                        transactions.totalPages(), transactions.size(),
                        transactions.number(), transactions.first(),
                        transactions.last(), transactions.empty()));
    }
}
