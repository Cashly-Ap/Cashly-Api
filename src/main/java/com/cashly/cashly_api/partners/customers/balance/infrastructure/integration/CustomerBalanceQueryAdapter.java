package com.cashly.cashly_api.partners.customers.balance.infrastructure.integration;

import com.cashly.cashly_api.partners.customers.balance.application.dto.response.BalanceTransactionResponse;
import com.cashly.cashly_api.partners.customers.balance.application.dto.response.CustomerBalanceResponse;
import com.cashly.cashly_api.partners.customers.balance.application.get.use_case.GetCustomerBalanceUseCase;
import com.cashly.cashly_api.partners.customers.balance.application.ports.in.CustomerBalanceQuery;
import com.cashly.cashly_api.shared.dto.PageResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CustomerBalanceQueryAdapter implements CustomerBalanceQuery {

    private final GetCustomerBalanceUseCase getCustomerBalance;

    public CustomerBalanceQueryAdapter(
            GetCustomerBalanceUseCase getCustomerBalance) {
        this.getCustomerBalance = getCustomerBalance;
    }

    @Override
    public BalanceSummary getBalance(UUID customerId) {
        CustomerBalanceResponse response = getCustomerBalance
                .execute(customerId);
        return new BalanceSummary(response.customerId(),
                response.totalBalance(), response.createdAt(),
                response.updatedAt());
    }

    @Override
    public TransactionPage getTransactions(UUID customerId, int page,
            int size, java.util.List<String> types) {
        PageResponse<BalanceTransactionResponse> result = getCustomerBalance
                .getTransactions(customerId, page, size, types);
        return new TransactionPage(result.content().stream()
                .map(item -> new TransactionView(item.id(), item.customerId(),
                        item.type(), item.amount(), item.referenceType(),
                        item.referenceId(), item.number(),
                        item.referenceNumber(), item.createdBy(),
                        item.createdAt()))
                .toList(), result.totalElements(), result.totalPages(),
                result.size(), result.number(), result.first(), result.last(),
                result.empty());
    }
}
