package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_sales_report_excel.services;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportFilter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportExcelPort;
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
@DisplayName("GenerateSalesReportExcelUseCaseImpl Unit Tests")
class GenerateSalesReportExcelUseCaseImplTest {

    @Mock
    private SalesReportQueryGateway query;

    @Mock
    private SalesReportExcelPort excelPort;

    @InjectMocks
    private GenerateSalesReportExcelUseCaseImpl useCase;

    @Test
    @DisplayName("should build the report data and delegate Excel generation")
    void should_generate_excel() {
        SalesReportFilter filter = new SalesReportFilter(null, null, null,
                "SIMPLE");
        SalesReportData data = new SalesReportData(LocalDateTime.now(), null,
                null, "SIMPLE", List.of(), List.of(),
                new SalesReportData.Totals(0, BigDecimal.ZERO,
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
