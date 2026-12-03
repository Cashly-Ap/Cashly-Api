package com.cashly.cashly_api.finance.treasury.payables.application.customer_debt.use_case;

import com.cashly.cashly_api.finance.treasury.payables.application.dto.response.SupplierDebtOverviewResponse;
import com.cashly.cashly_api.finance.treasury.payables.application.dto.response.SupplierDebtSummaryResponse;
import com.cashly.cashly_api.finance.treasury.payables.application.dto.response.SupplierPurchaseDebtResponse;
import com.cashly.cashly_api.finance.treasury.payables.application.supplier_purchases.use_case.GetSupplierPurchasesUseCase;
import com.cashly.cashly_api.finance.treasury.payments.payable.application.ports.in.SupplierBalanceQuery;
import com.cashly.cashly_api.shared.dto.PageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetSupplierDebtOverviewUseCase Unit Tests")
class GetSupplierDebtOverviewUseCaseTest {

    @Mock
    private GetSupplierDebtUseCase supplierDebt;

    @Mock
    private GetSupplierPurchasesUseCase supplierPurchases;

    @Mock
    private SupplierBalanceQuery supplierBalance;

    private GetSupplierDebtOverviewUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetSupplierDebtOverviewUseCase(supplierDebt,
                supplierPurchases, supplierBalance);
    }

    @Test
    @DisplayName("should combine summary, purchases, balance and transactions")
    void shouldCombineOverviewData() {
        UUID supplierId = UUID.randomUUID();
        SupplierDebtSummaryResponse summary = new SupplierDebtSummaryResponse(
                supplierId, "Proveedor", "J-123", null, null, BigDecimal.TEN,
                BigDecimal.ZERO, BigDecimal.TEN, 30, BigDecimal.valueOf(100),
                BigDecimal.valueOf(90), BigDecimal.ZERO, 4L, 1L);
        PageResponse<SupplierPurchaseDebtResponse> purchases = new PageResponse<>(
                List.of(), 0L, 0, 20, 0, true, true, true);
        SupplierBalanceQuery.BalanceSummary balance = new SupplierBalanceQuery.BalanceSummary(
                supplierId, BigDecimal.ZERO, null, null);
        SupplierBalanceQuery.TransactionPage transactions = new SupplierBalanceQuery.TransactionPage(
                List.of(), 0L, 0, 10, 0, true, true, true);

        when(supplierDebt.execute(supplierId)).thenReturn(summary);
        when(supplierPurchases.execute(supplierId, null, null, null, null,
                null, null, null, 0, 20, false)).thenReturn(purchases);
        when(supplierBalance.getBalance(supplierId)).thenReturn(balance);
        when(supplierBalance.getTransactions(supplierId, 0, 10, List.of("ALL")))
                .thenReturn(transactions);

        SupplierDebtOverviewResponse result = useCase.execute(supplierId, 0,
                20, 0, 10, "ALL");

        assertEquals(summary, result.summary());
        assertEquals(purchases, result.purchases());
        assertEquals(balance, result.balance());
        assertEquals(transactions.content(), result.transactions().content());
        verify(supplierDebt).execute(supplierId);
        verify(supplierPurchases).execute(supplierId, null, null, null, null,
                null, null, null, 0, 20, false);
        verify(supplierBalance).getTransactions(supplierId, 0, 10, List.of("ALL"));
    }
}
