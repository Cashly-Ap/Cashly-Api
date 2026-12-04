package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_sales_report_pdf.services;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportFilter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportPdfPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportQueryGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GenerateSalesReportPdfUseCaseImpl Unit Tests")
class GenerateSalesReportPdfUseCaseImplTest {

    @Mock
    private SalesReportQueryGateway query;

    @Mock
    private SalesReportPdfPort pdfPort;

    @InjectMocks
    private GenerateSalesReportPdfUseCaseImpl useCase;

    @Test
    @DisplayName("should build the report data and delegate PDF generation")
    void should_generate_pdf() {
        SalesReportFilter filter = new SalesReportFilter(null, null, null,
                "DETAILED");
        SalesReportData data = new SalesReportData(LocalDateTime.now(), null,
                null, "DETAILED", List.of(), List.of(),
                new SalesReportData.Totals(0, BigDecimal.ZERO,
                        BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                        BigDecimal.ZERO));
        byte[] pdf = {1, 2, 3};

        when(query.query(filter)).thenReturn(data);
        when(pdfPort.generatePdf(data)).thenReturn(pdf);

        assertThat(useCase.execute(filter)).isEqualTo(pdf);
        verify(query).query(filter);
        verify(pdfPort).generatePdf(data);
    }
}
