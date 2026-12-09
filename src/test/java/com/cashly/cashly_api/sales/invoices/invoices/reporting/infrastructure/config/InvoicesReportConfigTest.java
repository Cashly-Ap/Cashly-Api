package com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.config;

import com.cashly.cashly_api.shared.infrastructure.pdf.PdfBranding;
import com.cashly.cashly_api.shared.domain.services.CompanyFeatureFlags;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.InvoiceReportQueryGateway;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.InvoicePdfPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.InvoicesReportPdfPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportExcelPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportPdfPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportQueryGateway;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.TopProductsReportExcelPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.TopProductsReportPdfPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.persistence.repositories.SalesReportJpaRepository;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.persistence.repositories.TopProductsReportJpaRepository;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_invoice_pdf.use_case.GenerateInvoicePdfUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_invoices_report_pdf.use_case.GenerateInvoicesReportPdfUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
@DisplayName("InvoicesReportConfig Unit Tests")
class InvoicesReportConfigTest {

    @Mock
    private InvoiceReportQueryGateway getInvoiceByIdUseCase;

    @Mock
    private InvoicePdfPort invoicePdfPort;

    @Mock
    private InvoicesReportPdfPort invoicesReportPdfPort;

    @Mock
    private SalesReportJpaRepository salesReportJpaRepository;

    @Mock
    private SalesReportPdfPort salesReportPdfPort;

    @Mock
    private SalesReportExcelPort salesReportExcelPort;

    @Mock
    private TopProductsReportJpaRepository topProductsReportJpaRepository;

    @Mock
    private TopProductsReportPdfPort topProductsReportPdfPort;

    @Mock
    private TopProductsReportExcelPort topProductsReportExcelPort;

    @Test
    @DisplayName("should create use case beans")
    void should_create_use_case_beans() {
        var config = new InvoicesReportConfig();

        var generateInvoicePdf = config.generateInvoicePdfUseCase(
                getInvoiceByIdUseCase, invoicePdfPort);
        assertNotNull(generateInvoicePdf);

        var generateReportPdf = config.generateInvoicesReportPdfUseCase(
                getInvoiceByIdUseCase, invoicesReportPdfPort);
        assertNotNull(generateReportPdf);
    }

    @Test
    @DisplayName("should create port beans")
    void should_create_port_beans() {
        var config = new InvoicesReportConfig();

        assertNotNull(config.invoicePdfPort(new PdfBranding(),
                CompanyFeatureFlags.allEnabled()));
        assertNotNull(config.invoicesReportPdfPort(new PdfBranding()));
        assertNotNull(config.salesReportPdfPort(new PdfBranding(),
                CompanyFeatureFlags.allEnabled()));
        assertNotNull(config.salesReportExcelPort(
                CompanyFeatureFlags.allEnabled()));
    }

    @Test
    @DisplayName("should create sales report beans")
    void should_create_sales_report_beans() {
        var config = new InvoicesReportConfig();
        SalesReportQueryGateway gateway = config
                .salesReportQueryGateway(salesReportJpaRepository);

        assertNotNull(gateway);
        assertNotNull(config.generateSalesReportPdfUseCase(gateway,
                salesReportPdfPort));
        assertNotNull(config.generateSalesReportExcelUseCase(gateway,
                salesReportExcelPort));
    }

    @Test
    @DisplayName("should create top products report beans")
    void should_create_top_products_report_beans() {
        var config = new InvoicesReportConfig();
        var gateway = config.topProductsReportQueryGateway(
                topProductsReportJpaRepository);

        assertNotNull(gateway);
        assertNotNull(config.topProductsReportPdfPort(new PdfBranding(),
                CompanyFeatureFlags.allEnabled()));
        assertNotNull(config.topProductsReportExcelPort(
                CompanyFeatureFlags.allEnabled()));
        assertNotNull(config.generateTopProductsReportPdfUseCase(gateway,
                topProductsReportPdfPort));
        assertNotNull(config.generateTopProductsReportExcelUseCase(gateway,
                topProductsReportExcelPort));
    }
}
