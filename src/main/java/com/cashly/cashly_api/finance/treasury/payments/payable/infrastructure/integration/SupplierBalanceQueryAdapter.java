package com.cashly.cashly_api.finance.treasury.payments.payable.infrastructure.integration;

import com.cashly.cashly_api.finance.treasury.payments.payable.application.balance.use_case.GetSupplierBalanceUseCase;
import com.cashly.cashly_api.finance.treasury.payments.payable.application.dto.response.SupplierBalanceResponse;
import com.cashly.cashly_api.finance.treasury.payments.payable.application.dto.response.SupplierBalanceTransactionResponse;
import com.cashly.cashly_api.finance.treasury.payments.payable.application.ports.in.SupplierBalanceQuery;
import com.cashly.cashly_api.shared.dto.PageResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SupplierBalanceQueryAdapter implements SupplierBalanceQuery {

    private final GetSupplierBalanceUseCase getSupplierBalance;

    public SupplierBalanceQueryAdapter(
            GetSupplierBalanceUseCase getSupplierBalance) {
        this.getSupplierBalance = getSupplierBalance;
    }

    @Override
    public BalanceSummary getBalance(UUID supplierId) {
        SupplierBalanceResponse response = getSupplierBalance.execute(supplierId);
        return new BalanceSummary(response.supplierId(),
                response.totalBalance(), response.createdAt(),
                response.updatedAt());
    }

    @Override
    public TransactionPage getTransactions(UUID supplierId, int page,
            int size, java.util.List<String> types) {
        PageResponse<SupplierBalanceTransactionResponse> result = getSupplierBalance
                .transactions(supplierId, page, size, types);
        return new TransactionPage(result.content().stream()
                .map(item -> new TransactionView(item.id(), item.supplierId(),
                        item.type(), item.amount(), item.referenceType(),
                        item.referenceId(), item.number(),
                        item.referenceNumber(), item.createdBy(),
                        item.createdAt()))
                .toList(), result.totalElements(), result.totalPages(),
                result.size(), result.number(), result.first(), result.last(),
                result.empty());
    }
}
