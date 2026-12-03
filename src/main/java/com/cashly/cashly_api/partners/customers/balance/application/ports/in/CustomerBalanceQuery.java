package com.cashly.cashly_api.partners.customers.balance.application.ports.in;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface CustomerBalanceQuery {

    BalanceSummary getBalance(UUID customerId);

    TransactionPage getTransactions(UUID customerId, int page, int size,
            List<String> types);

    record BalanceSummary(UUID customerId, BigDecimal totalBalance,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
    }

    record TransactionView(UUID id, UUID customerId, String type,
            BigDecimal amount, String referenceType, UUID referenceId,
            String number, String referenceNumber, UUID createdBy,
            LocalDateTime createdAt) {
    }

    record TransactionPage(List<TransactionView> content, long totalElements,
            int totalPages, int size, int number, boolean first, boolean last,
            boolean empty) {
    }
}
