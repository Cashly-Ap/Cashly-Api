package com.cashly.cashly_api.finance.treasury.payables.infrastructure.web;

import com.cashly.cashly_api.finance.treasury.payables.application.customer_debt.use_case.GetSupplierDebtOverviewUseCase;
import com.cashly.cashly_api.finance.treasury.payables.application.customer_debt.use_case.GetSupplierDebtUseCase;
import com.cashly.cashly_api.finance.treasury.payables.application.customer_debt.use_case.SearchSupplierDebtUseCase;
import com.cashly.cashly_api.finance.treasury.payables.application.dto.response.SupplierDebtOverviewResponse;
import com.cashly.cashly_api.finance.treasury.payables.application.dto.response.SupplierDebtSummaryResponse;
import com.cashly.cashly_api.finance.treasury.payables.application.dto.response.SupplierPurchaseDebtResponse;
import com.cashly.cashly_api.finance.treasury.payments.payable.application.ports.in.SupplierBalanceQuery;
import com.cashly.cashly_api.shared.dto.PageResponse;
import com.cashly.cashly_api.finance.treasury.payables.application.payment_history.use_case.GetPayablePaymentHistoryUseCase;
import com.cashly.cashly_api.finance.treasury.payables.application.summary.use_case.GetPayablesSummaryUseCase;
import com.cashly.cashly_api.finance.treasury.payables.application.supplier_purchases.use_case.GetSupplierPurchasesUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PayablesController Unit Tests")
class PayablesControllerTest {

    @Mock
    private GetPayablesSummaryUseCase summary;

    @Mock
    private SearchSupplierDebtUseCase search;

    @Mock
    private GetSupplierDebtUseCase detail;

    @Mock
    private GetSupplierDebtOverviewUseCase overview;

    @Mock
    private GetSupplierPurchasesUseCase purchases;

    @Mock
    private GetPayablePaymentHistoryUseCase paymentHistory;

    @InjectMocks
    private PayablesController payablesController;

    @Test
    @DisplayName("should return supplier summary with purchase count")
    void shouldReturnSupplierSummaryWithPurchaseCount() {
        UUID supplierId = UUID.randomUUID();
        SupplierDebtSummaryResponse response = new SupplierDebtSummaryResponse(
                supplierId, "Proveedor", "J-123", null, null,
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, 30,
                BigDecimal.valueOf(100), BigDecimal.valueOf(90),
                BigDecimal.ZERO, 4L, 1L);
        when(detail.execute(supplierId)).thenReturn(response);

        SupplierDebtSummaryResponse result = payablesController
                .getSupplier(supplierId);

        assertNotNull(result);
        assertEquals(4L, result.purchasesWithDebtCount());
        verify(detail).execute(supplierId);
    }

    @Test
    @DisplayName("should return supplier overview with summary and pages")
    void shouldReturnSupplierOverview() {
        UUID supplierId = UUID.randomUUID();
        SupplierDebtSummaryResponse summary = new SupplierDebtSummaryResponse(
                supplierId, "Proveedor", "J-123", null, null,
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, 30,
                BigDecimal.valueOf(100), BigDecimal.valueOf(90),
                BigDecimal.ZERO, 4L, 1L);
        PageResponse<SupplierPurchaseDebtResponse> purchasesPage = new PageResponse<>(
                java.util.List.of(), 0L, 0, 20, 0, true, true, true);
        SupplierBalanceQuery.BalanceSummary balance = new SupplierBalanceQuery.BalanceSummary(
                supplierId, BigDecimal.ZERO, null, null);
        PageResponse<SupplierBalanceQuery.TransactionView> transactionsPage = new PageResponse<>(
                java.util.List.of(), 0L, 0, 10, 0, true, true, true);
        SupplierDebtOverviewResponse response = new SupplierDebtOverviewResponse(
                summary, purchasesPage, balance, transactionsPage);
        when(overview.execute(supplierId, 0, 20, 0, 10, "ALL"))
                .thenReturn(response);

        SupplierDebtOverviewResponse result = payablesController
                .getSupplierOverview(supplierId, 0, 20, 0, 10, "ALL");

        assertEquals(4L, result.summary().purchasesWithDebtCount());
        verify(overview).execute(supplierId, 0, 20, 0, 10, "ALL");
    }
}
