package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_top_products_report_excel.services;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportFilter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.TopProductsReportExcelPort;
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
@DisplayName("GenerateTopProductsReportExcelUseCaseImpl Unit Tests")
class GenerateTopProductsReportExcelUseCaseImplTest {

    @Mock
    private TopProductsReportQueryGateway query;

    @Mock
    private TopProductsReportExcelPort excelPort;

    @InjectMocks
    private GenerateTopProductsReportExcelUseCaseImpl useCase;

    @Test
    @DisplayName("should delegate to the Excel port")
    void should_generate_excel() {
        TopProductReportFilter filter = new TopProductReportFilter(null, null, null,
                null);
        TopProductReportData data = new TopProductReportData(
                LocalDateTime.now(), null, null, null, List.of(),
                new TopProductReportData.Totals(0, BigDecimal.ZERO,
                        BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                        BigDecimal.ZERO));
        byte[] excel = {4, 5, 6};
        when(query.query(filter)).thenReturn(data);
        when(excelPort.generateExcel(data)).thenReturn(excel);

        assertThat(useCase.execute(filter)).isEqualTo(excel);
        verify(query).query(filter);
        verify(excelPort).generateExcel(data);
    }
}
