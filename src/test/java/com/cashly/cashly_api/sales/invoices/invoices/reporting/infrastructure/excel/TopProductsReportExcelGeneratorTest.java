package com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.excel;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TopProductsReportExcelGenerator Unit Tests")
class TopProductsReportExcelGeneratorTest {

    @Test
    @DisplayName("should render a top products workbook")
    void should_render_excel() {
        byte[] excel = new TopProductsReportExcelGenerator()
                .generateExcel(data());

        assertThat(excel).isNotEmpty();
        assertThat(excel[0]).isEqualTo((byte) 'P');
        assertThat(excel[1]).isEqualTo((byte) 'K');
    }

    private static TopProductReportData data() {
        TopProductReportRow row = new TopProductReportRow(1, "product-1",
                "P-001", "Coffee", 5L, new BigDecimal("20.00"),
                new BigDecimal("2.00"), new BigDecimal("7.00"),
                new BigDecimal("200.00"), new BigDecimal("10.00"),
                new BigDecimal("190.00"));
        return new TopProductReportData(LocalDateTime.now(),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), 10,
                List.of(row),
                new TopProductReportData.Totals(1, new BigDecimal("20.00"),
                        new BigDecimal("2.00"), new BigDecimal("200.00"),
                        new BigDecimal("10.00"), new BigDecimal("190.00")));
    }
}
