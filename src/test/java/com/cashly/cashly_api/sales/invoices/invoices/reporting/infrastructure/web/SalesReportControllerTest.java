package com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.web;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportFilter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportFilter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_sales_report_excel.use_case.GenerateSalesReportExcelUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_sales_report_pdf.use_case.GenerateSalesReportPdfUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_top_products_report_excel.use_case.GenerateTopProductsReportExcelUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_top_products_report_pdf.use_case.GenerateTopProductsReportPdfUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SalesReportController Unit Tests")
class SalesReportControllerTest {

    @Mock
    private GenerateSalesReportPdfUseCase generateSalesReportPdfUseCase;

    @Mock
    private GenerateSalesReportExcelUseCase generateSalesReportExcelUseCase;

    @Mock
    private GenerateTopProductsReportPdfUseCase generateTopProductsReportPdfUseCase;

    @Mock
    private GenerateTopProductsReportExcelUseCase generateTopProductsReportExcelUseCase;

    @Test
    @DisplayName("should return the sales by customer PDF as attachment")
    void should_return_pdf() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        List<UUID> customers = List.of(UUID.randomUUID());
        SalesReportFilter filter = new SalesReportFilter(from, to, customers,
                "DETAILED");
        byte[] pdf = "pdf".getBytes();
        when(generateSalesReportPdfUseCase.execute(filter)).thenReturn(pdf);

        ResponseEntity<byte[]> response = controller().getSalesReportPdf(from,
                to, customers, "DETAILED");

        assertThat(response.getHeaders().getContentType())
                .isEqualTo(MediaType.APPLICATION_PDF);
        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .contains("ventas-por-cliente-").contains(".pdf");
        assertThat(response.getBody()).isEqualTo(pdf);
        verify(generateSalesReportPdfUseCase).execute(filter);
    }

    @Test
    @DisplayName("should return the sales by customer Excel as attachment")
    void should_return_excel() {
        SalesReportFilter filter = new SalesReportFilter(null, null, null,
                "SIMPLE");
        byte[] excel = "excel".getBytes();
        when(generateSalesReportExcelUseCase.execute(filter)).thenReturn(excel);

        ResponseEntity<byte[]> response = controller().getSalesReportExcel(null,
                null, null, "SIMPLE");

        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .contains("ventas-por-cliente-").contains(".xlsx");
        assertThat(response.getBody()).isEqualTo(excel);
        verify(generateSalesReportExcelUseCase).execute(filter);
    }

    @Test
    @DisplayName("should return the top products PDF with category and limit")
    void should_return_top_products_pdf() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        List<UUID> categories = List.of(UUID.randomUUID());
        TopProductReportFilter filter = new TopProductReportFilter(from, to,
                categories, 10);
        byte[] pdf = "top-pdf".getBytes();
        when(generateTopProductsReportPdfUseCase.execute(filter))
                .thenReturn(pdf);

        ResponseEntity<byte[]> response = controller()
                .getTopProductsReportPdf(from, to, categories, 10);

        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .contains("productos-mas-vendidos-").contains(".pdf");
        assertThat(response.getBody()).isEqualTo(pdf);
        verify(generateTopProductsReportPdfUseCase).execute(filter);
    }

    @Test
    @DisplayName("should return the top products Excel without a limit")
    void should_return_top_products_excel() {
        TopProductReportFilter filter = new TopProductReportFilter(null, null,
                null, null);
        byte[] excel = "top-excel".getBytes();
        when(generateTopProductsReportExcelUseCase.execute(filter))
                .thenReturn(excel);

        ResponseEntity<byte[]> response = controller()
                .getTopProductsReportExcel(null, null, null, null);

        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .contains("productos-mas-vendidos-").contains(".xlsx");
        assertThat(response.getBody()).isEqualTo(excel);
        verify(generateTopProductsReportExcelUseCase).execute(filter);
    }

    private SalesReportController controller() {
        return new SalesReportController(generateSalesReportPdfUseCase,
                generateSalesReportExcelUseCase,
                generateTopProductsReportPdfUseCase,
                generateTopProductsReportExcelUseCase);
    }
}
