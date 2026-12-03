package com.cashly.cashly_api.finance.treasury.payments.payable.application.balance.use_case;

import com.cashly.cashly_api.finance.treasury.payments.payable.application.dto.response.SupplierBalanceTransactionResponse;
import com.cashly.cashly_api.finance.treasury.payments.payable.application.ports.out.SupplierBalanceGateway;
import com.cashly.cashly_api.shared.dto.PageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetSupplierBalanceUseCase Unit Tests")
class GetSupplierBalanceUseCaseTest {

    @Mock
    private SupplierBalanceGateway balances;

    private GetSupplierBalanceUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetSupplierBalanceUseCase(balances);
    }

    @Test
    @DisplayName("should propagate type filter to gateway")
    void shouldPropagateTypeFilterToGateway() {
        UUID supplierId = UUID.randomUUID();
        SupplierBalanceGateway.TransactionView view = new SupplierBalanceGateway.TransactionView(
                UUID.randomUUID(), "PAYMENTS", BigDecimal.TEN,
                "SUPPLIER_PAYMENT", null, "P-1", null, null,
                LocalDateTime.now());
        when(balances.findTransactions(supplierId, 0, 10, List.of("PAYMENTS")))
                .thenReturn(new SupplierBalanceGateway.TransactionPage(
                        List.of(view), 1L, 1, 10, 0));

        PageResponse<SupplierBalanceTransactionResponse> result = useCase
                .transactions(supplierId, 0, 10, List.of("PAYMENTS"));

        assertEquals(1, result.content().size());
        assertEquals("PAYMENTS", result.content().get(0).type());
        verify(balances).findTransactions(supplierId, 0, 10, List.of("PAYMENTS"));
    }
}
