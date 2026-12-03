package com.cashly.cashly_api.finance.treasury.payables.application.customer_debt.use_case;

import com.cashly.cashly_api.finance.treasury.payables.application.dto.response.SupplierDebtOverviewResponse;
import com.cashly.cashly_api.finance.treasury.payables.application.supplier_purchases.use_case.GetSupplierPurchasesUseCase;
import com.cashly.cashly_api.finance.treasury.payments.payable.application.ports.in.SupplierBalanceQuery;
import com.cashly.cashly_api.shared.dto.PageResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.List;

public class GetSupplierDebtOverviewUseCase {

    private final GetSupplierDebtUseCase supplierDebt;
    private final GetSupplierPurchasesUseCase supplierPurchases;
    private final SupplierBalanceQuery supplierBalance;

    public GetSupplierDebtOverviewUseCase(GetSupplierDebtUseCase supplierDebt,
            GetSupplierPurchasesUseCase supplierPurchases,
            SupplierBalanceQuery supplierBalance) {
        this.supplierDebt = supplierDebt;
        this.supplierPurchases = supplierPurchases;
        this.supplierBalance = supplierBalance;
    }

    @Transactional(readOnly = true)
    public SupplierDebtOverviewResponse execute(UUID supplierId,
            int purchasePage, int purchaseSize, int transactionPage,
            int transactionSize, String transactionType) {
        SupplierBalanceQuery.TransactionPage transactions = supplierBalance
                .getTransactions(supplierId, transactionPage, transactionSize,
                        transactionType == null ? List.of()
                                : List.of(transactionType));
        return new SupplierDebtOverviewResponse(
                supplierDebt.execute(supplierId),
                supplierPurchases.execute(supplierId, null, null, null, null,
                        null, null, null, purchasePage, purchaseSize, false),
                supplierBalance.getBalance(supplierId),
                new PageResponse<>(transactions.content(),
                        transactions.totalElements(),
                        transactions.totalPages(), transactions.size(),
                        transactions.number(), transactions.first(),
                        transactions.last(), transactions.empty()));
    }
}
