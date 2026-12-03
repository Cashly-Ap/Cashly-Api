package com.cashly.cashly_api.finance.treasury.payables.infrastructure.persistence.adapters;

import com.cashly.cashly_api.finance.treasury.payables.application.dto.response.SupplierDebtListResponse;
import com.cashly.cashly_api.finance.treasury.payables.application.dto.response.SupplierDebtSummaryResponse;
import com.cashly.cashly_api.finance.treasury.payables.application.dto.response.SupplierPurchaseDebtResponse;
import com.cashly.cashly_api.shared.dto.PageResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PayablesRepositoryAdapter Unit Tests")
class PayablesRepositoryAdapterTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query nativeQuery;

    private PayablesRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new PayablesRepositoryAdapter(entityManager);
        lenient().when(entityManager.createNativeQuery(anyString()))
                .thenReturn(nativeQuery);
        lenient().when(nativeQuery.setParameter(anyString(), any()))
                .thenReturn(nativeQuery);
        lenient().when(nativeQuery.setFirstResult(anyInt()))
                .thenReturn(nativeQuery);
        lenient().when(nativeQuery.setMaxResults(anyInt()))
                .thenReturn(nativeQuery);
    }

    @Test
    @DisplayName("should return payables summary with a single debt snapshot query")
    void shouldReturnPayablesSummaryWithSingleSnapshot() {
        doReturn(new Object[]{new BigDecimal("50000.00"), 5L, 12L,
                new BigDecimal("20000.00"), 4L, 3L,
                new BigDecimal("30000.00"), 8L, 5L,
                new BigDecimal("1000.00"), new BigDecimal("7000.00")})
                .when(nativeQuery).getSingleResult();

        var result = adapter.findSummary();

        assertThat(result.totalDebt())
                .isEqualByComparingTo(new BigDecimal("50000.00"));
        assertThat(result.totalSuppliersWithDebt()).isEqualTo(5L);
        assertThat(result.totalPurchasesWithDebt()).isEqualTo(12L);
        assertThat(result.overdueDebt())
                .isEqualByComparingTo(new BigDecimal("20000.00"));
        assertThat(result.totalPendingValidationAmount())
                .isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(result.totalSupplierBalance())
                .isEqualByComparingTo(new BigDecimal("7000.00"));
        verify(entityManager, times(1)).createNativeQuery(anyString());
    }

    @Test
    @DisplayName("should return supplier debt summary with purchase count and only one query")
    void shouldReturnSupplierDebtSummaryWithCount() {
        UUID supplierId = UUID.randomUUID();
        Object[] row = new Object[]{supplierId, "Proveedor Uno", "J-123",
                "+584141234567", "proveedor@test.com",
                new BigDecimal("30000.00"), new BigDecimal("1000.00"), 30,
                new BigDecimal("100000.00"), new BigDecimal("75000.00"),
                new BigDecimal("5000.00"), 2L, 7L};
        doReturn(Collections.singletonList(row)).when(nativeQuery).getResultList();

        SupplierDebtSummaryResponse result = adapter
                .findSupplierDebt(supplierId);

        assertThat(result.supplierId()).isEqualTo(supplierId);
        assertThat(result.supplierName()).isEqualTo("Proveedor Uno");
        assertThat(result.totalDebt())
                .isEqualByComparingTo(new BigDecimal("30000.00"));
        assertThat(result.purchasesWithDebtCount()).isEqualTo(7L);
        assertThat(result.pendingPaymentsCount()).isEqualTo(2L);

        verify(entityManager, times(1)).createNativeQuery(anyString());
    }

    @Test
    @DisplayName("should compute total only once when searching suppliers with debt")
    void shouldComputeTotalOnceWhenSearchingSuppliers() {
        UUID supplierId = UUID.randomUUID();
        Object[] row = new Object[]{supplierId, "Proveedor Dos", "J-456",
                new BigDecimal("10000.00"), BigDecimal.ZERO, 3L,
                Date.valueOf(LocalDate.now().plusDays(5)), 30,
                new BigDecimal("50000.00"), new BigDecimal("40000.00"),
                BigDecimal.ZERO};
        doReturn(Collections.singletonList(row)).when(nativeQuery).getResultList();
        doReturn(1L).when(nativeQuery).getSingleResult();

        PageResponse<SupplierDebtListResponse> result = adapter
                .findSuppliersWithDebt(null, 0, 10, null, null);

        assertThat(result.content()).hasSize(1);
        assertThat(result.totalElements()).isEqualTo(1L);
        verify(entityManager, times(2)).createNativeQuery(anyString());
    }

    @Test
    @DisplayName("should use a simple count without pending payment subqueries")
    void shouldUseSimpleCountForPurchases() {
        UUID supplierId = UUID.randomUUID();
        Object[] row = new Object[]{UUID.randomUUID(), "CMP-1", "PENDING",
                "CREDIT", Date.valueOf(LocalDate.now()),
                Date.valueOf(LocalDate.now().plusDays(10)),
                new BigDecimal("1000.00"), BigDecimal.ZERO, BigDecimal.ZERO,
                new BigDecimal("1000.00"), new BigDecimal("1000.00"), null,
                null};
        doReturn(Collections.singletonList(row)).when(nativeQuery).getResultList();
        doReturn(1L).when(nativeQuery).getSingleResult();

        PageResponse<SupplierPurchaseDebtResponse> result = adapter
                .findSupplierPurchases(supplierId, null, null, null, null, null,
                        null, null, 0, 10, false);

        assertThat(result.content()).hasSize(1);
        assertThat(result.totalElements()).isEqualTo(1L);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor
                .forClass(String.class);
        verify(entityManager, times(2)).createNativeQuery(sqlCaptor.capture());
        String countSql = sqlCaptor.getAllValues().get(1);
        assertThat(countSql).startsWith("SELECT COUNT(*) FROM purchases p");
        assertThat(countSql).doesNotContain("LIMIT 1");
    }
}
