package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_top_products_report_pdf.services;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportFilter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.TopProductsReportPdfPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.TopProductsReportQueryGateway;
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
@DisplayName("GenerateTopProductsReportPdfUseCaseImpl Unit Tests")
class GenerateTopProductsReportPdfUseCaseImplTest {

    @Mock
    private TopProductsReportQueryGateway query;

    @Mock
    private TopProductsReportPdfPort pdfPort;

    @InjectMocks
    private GenerateTopProductsReportPdfUseCaseImpl useCase;

    @Test
    @DisplayName("should delegate to the PDF port")
    void should_generate_pdf() {
        TopProductReportFilter filter = new TopProductReportFilter(null, null, null,
                10);
        TopProductReportData data = new TopProductReportData(
                LocalDateTime.now(), null, null, 10, List.of(),
                new TopProductReportData.Totals(0, BigDecimal.ZERO,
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
