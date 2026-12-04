package com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.persistence.adapters;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportFilter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.persistence.repositories.TopProductsReportJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TopProductsReportQueryAdapter Unit Tests")
class TopProductsReportQueryAdapterTest {

    @Mock
    private TopProductsReportJpaRepository repository;

    @Test
    @DisplayName("should rank products and attach current stock")
    void should_rank_products() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        when(repository.findBestSellers(from, to, null, PageRequest.of(0, 10)))
                .thenReturn(List.<Object[]>of(
                        new Object[]{first, "P-1", "Coffee", 5L,
                                new BigDecimal("20.00"),
                                new BigDecimal("2.00"),
                                new BigDecimal("200.00"),
                                new BigDecimal("10.00")},
                        new Object[]{second, "P-2", "Water", 3L,
                                new BigDecimal("15.00"),
                                new BigDecimal("0.00"),
                                new BigDecimal("90.00"),
                                new BigDecimal("0.00")}));
        when(repository.stockByProductIds(List.of(first, second)))
                .thenReturn(List.<Object[]>of(
                        new Object[]{first, new BigDecimal("7.00")},
                        new Object[]{second, new BigDecimal("4.00")}));

        TopProductReportData data = new TopProductsReportQueryAdapter(
                repository)
                .query(new TopProductReportFilter(from, to, null, 10));

        assertThat(data.rows()).hasSize(2);
        assertThat(data.rows().get(0).rank()).isEqualTo(1);
        assertThat(data.rows().get(0).name()).isEqualTo("Coffee");
        assertThat(data.rows().get(0).stockQuantity())
                .isEqualByComparingTo("7.00");
        assertThat(data.rows().get(0).netTotal())
                .isEqualByComparingTo("190.00");
        assertThat(data.rows().get(1).rank()).isEqualTo(2);
        assertThat(data.totals().products()).isEqualTo(2);
        assertThat(data.totals().quantity()).isEqualByComparingTo("35.00");
        assertThat(data.totals().netTotal()).isEqualByComparingTo("280.00");
    }

    @Test
    @DisplayName("should request every product when no limit is provided")
    void should_return_all_when_unlimited() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        when(repository.findBestSellers(from, to, null, Pageable.unpaged()))
                .thenReturn(List.of());

        TopProductReportData data = new TopProductsReportQueryAdapter(
                repository)
                .query(new TopProductReportFilter(from, to, null, null));

        assertThat(data.rows()).isEmpty();
        assertThat(data.limit()).isNull();
        assertThat(data.totals().products()).isZero();
    }
}
