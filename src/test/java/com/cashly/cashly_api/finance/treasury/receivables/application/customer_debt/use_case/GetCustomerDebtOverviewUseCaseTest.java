package com.cashly.cashly_api.finance.treasury.receivables.application.customer_debt.use_case;

import com.cashly.cashly_api.finance.treasury.receivables.application.customer_invoices.use_case.GetCustomerInvoicesUseCase;
import com.cashly.cashly_api.finance.treasury.receivables.application.dto.response.CustomerDebtOverviewResponse;
import com.cashly.cashly_api.finance.treasury.receivables.application.dto.response.CustomerDebtSummaryResponse;
import com.cashly.cashly_api.finance.treasury.receivables.application.dto.response.CustomerInvoiceDebtResponse;
import com.cashly.cashly_api.partners.customers.balance.application.ports.in.CustomerBalanceQuery;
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
@DisplayName("GetCustomerDebtOverviewUseCase Unit Tests")
class GetCustomerDebtOverviewUseCaseTest {

    @Mock
    private GetCustomerDebtUseCase customerDebt;

    @Mock
    private GetCustomerInvoicesUseCase customerInvoices;

    @Mock
    private CustomerBalanceQuery customerBalance;

    private GetCustomerDebtOverviewUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetCustomerDebtOverviewUseCase(customerDebt,
                customerInvoices, customerBalance);
    }

    @Test
    @DisplayName("should combine summary, invoices, balance and transactions")
    void shouldCombineOverviewData() {
        UUID customerId = UUID.randomUUID();
        CustomerDebtSummaryResponse summary = new CustomerDebtSummaryResponse(
                customerId, "Cliente", "J-123", null, null, BigDecimal.TEN,
                BigDecimal.ZERO, BigDecimal.TEN, BigDecimal.valueOf(100),
                BigDecimal.valueOf(90), BigDecimal.ZERO, 2L, 0L);
        PageResponse<CustomerInvoiceDebtResponse> invoices = new PageResponse<>(
                List.of(), 0L, 0, 20, 0, true, true, true);
        CustomerBalanceQuery.BalanceSummary balance = new CustomerBalanceQuery.BalanceSummary(
                customerId, BigDecimal.ZERO, null, null);
        CustomerBalanceQuery.TransactionPage transactions = new CustomerBalanceQuery.TransactionPage(
                List.of(), 0L, 0, 10, 0, true, true, true);

        when(customerDebt.execute(customerId)).thenReturn(summary);
        when(customerInvoices.execute(customerId, null, null, null, null, null,
                null, null, 0, 20)).thenReturn(invoices);
        when(customerBalance.getBalance(customerId)).thenReturn(balance);
        when(customerBalance.getTransactions(customerId, 0, 10, List.of("ALL")))
                .thenReturn(transactions);

        CustomerDebtOverviewResponse result = useCase.execute(customerId, 0,
                20, 0, 10, "ALL");

        assertEquals(summary, result.summary());
        assertEquals(invoices, result.invoices());
        assertEquals(balance, result.balance());
        assertEquals(transactions.content(), result.transactions().content());
        verify(customerDebt).execute(customerId);
        verify(customerInvoices).execute(customerId, null, null, null, null,
                null, null, null, 0, 20);
        verify(customerBalance).getTransactions(customerId, 0, 10, List.of("ALL"));
    }
}
