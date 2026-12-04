package com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.pdf;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportDetailLine;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportRow;
import com.cashly.cashly_api.shared.infrastructure.pdf.PdfBranding;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SalesReportPdfGenerator Unit Tests")
class SalesReportPdfGeneratorTest {

    @Test
    @DisplayName("should render a detailed customer PDF")
    void should_render_detailed_pdf() {
        byte[] pdf = new SalesReportPdfGenerator(new PdfBranding())
                .generatePdf(data("DETAILED"));

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }

    @Test
    @DisplayName("should render a simple customer PDF")
    void should_render_simple_pdf() {
        byte[] pdf = new SalesReportPdfGenerator(new PdfBranding())
                .generatePdf(data("SIMPLE"));

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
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
