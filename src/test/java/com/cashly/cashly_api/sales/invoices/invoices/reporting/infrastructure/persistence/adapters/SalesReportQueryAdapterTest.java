package com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.persistence.adapters;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportFilter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.persistence.repositories.SalesReportJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SalesReportQueryAdapter Unit Tests")
class SalesReportQueryAdapterTest {

    @Mock
    private SalesReportJpaRepository repository;

    @Test
    @DisplayName("should aggregate customers and subtract returns")
    void should_aggregate_customers() {
        UUID customerId = UUID.randomUUID();
        when(repository.aggregateByCustomer(null, null, null))
                .thenReturn(List.<Object[]>of(new Object[]{customerId, "ACME",
                        3L, new BigDecimal("10.00"),
                        new BigDecimal("100.00"), new BigDecimal("5.00")}));

        SalesReportData data = adapter().query(new SalesReportFilter(null,
                null, null, "SIMPLE"));

        assertThat(data.rows()).hasSize(1);
        assertThat(data.rows().getFirst().groupLabel()).isEqualTo("ACME");
        assertThat(data.rows().getFirst().invoiceCount()).isEqualTo(3);
        assertThat(data.rows().getFirst().netTotal())
                .isEqualByComparingTo("95.00");
        assertThat(data.totals().grossTotal()).isEqualByComparingTo("100.00");
        assertThat(data.totals().netTotal()).isEqualByComparingTo("95.00");
        assertThat(data.totals().groups()).isEqualTo(1);
        assertThat(data.details()).isEmpty();
    }

    @Test
    @DisplayName("should aggregate product detail lines inside each customer")
    void should_aggregate_customer_details() {
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        when(repository.aggregateByCustomer(from, to, List.of(customerId)))
                .thenReturn(List.<Object[]>of(new Object[]{customerId, "ACME",
                        2L, new BigDecimal("10.00"),
                        new BigDecimal("100.00"), new BigDecimal("5.00")}));
        when(repository.detailByCustomerProduct(from, to,
                List.of(customerId))).thenReturn(List.<Object[]>of(
                        new Object[]{customerId, productId, "P-001", "Widget",
                                2L, new BigDecimal("10.00"),
                                new BigDecimal("1.00"),
                                new BigDecimal("100.00"),
                                new BigDecimal("5.00")}));

        SalesReportData data = adapter().query(new SalesReportFilter(from, to,
                List.of(customerId), "DETAILED"));

        assertThat(data.rows()).hasSize(1);
        assertThat(data.details()).hasSize(1);
        assertThat(data.details().getFirst().groupKey())
                .isEqualTo(customerId.toString());
        assertThat(data.details().getFirst().code()).isEqualTo("P-001");
        assertThat(data.details().getFirst().label()).isEqualTo("Widget");
        assertThat(data.details().getFirst().quantity())
                .isEqualByComparingTo("10.00");
        assertThat(data.details().getFirst().returnedQuantity())
                .isEqualByComparingTo("1.00");
        assertThat(data.totals().returnedQuantity())
                .isEqualByComparingTo("1.00");
    }

    private SalesReportQueryAdapter adapter() {
        return new SalesReportQueryAdapter(repository);
    }
}
