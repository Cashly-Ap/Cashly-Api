package com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.excel;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportDetailLine;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SalesReportExcelGenerator Unit Tests")
class SalesReportExcelGeneratorTest {

    @Test
    @DisplayName("should render a detailed customer workbook")
    void should_render_detailed_excel() {
        byte[] excel = new SalesReportExcelGenerator()
                .generateExcel(data("DETAILED"));

        assertThat(excel).isNotEmpty();
        assertThat(excel[0]).isEqualTo((byte) 'P');
        assertThat(excel[1]).isEqualTo((byte) 'K');
    }

    @Test
    @DisplayName("should render a simple customer workbook")
    void should_render_simple_excel() {
        byte[] excel = new SalesReportExcelGenerator()
                .generateExcel(data("SIMPLE"));

        assertThat(excel).isNotEmpty();
        assertThat(excel[0]).isEqualTo((byte) 'P');
        assertThat(excel[1]).isEqualTo((byte) 'K');
    }

    private static SalesReportData data(String mode) {
        SalesReportRow row = new SalesReportRow("customer-1", "ACME", 2L,
                new BigDecimal("4.00"), new BigDecimal("50.00"),
                new BigDecimal("2.00"), new BigDecimal("48.00"));
        boolean detailed = "DETAILED".equals(mode);
        List<SalesReportDetailLine> details = detailed
                ? List.of(new SalesReportDetailLine("customer-1", "P-001",
                        "Widget", 2L, new BigDecimal("4.00"),
                        new BigDecimal("1.00"), new BigDecimal("50.00"),
                        new BigDecimal("2.00"), new BigDecimal("48.00")))
                : List.of();
        return new SalesReportData(LocalDateTime.now(),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), mode,
                List.of(row), details,
                new SalesReportData.Totals(1, new BigDecimal("4.00"),
                        new BigDecimal("1.00"), new BigDecimal("50.00"),
                        new BigDecimal("2.00"), new BigDecimal("48.00")));
    }
}
