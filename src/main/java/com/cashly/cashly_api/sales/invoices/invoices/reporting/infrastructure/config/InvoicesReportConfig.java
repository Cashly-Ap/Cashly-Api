package com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.config;

import com.cashly.cashly_api.shared.infrastructure.pdf.PdfBranding;
import com.cashly.cashly_api.shared.domain.services.CompanyFeatureFlags;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.InvoicePdfPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.InvoicesReportPdfPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportExcelPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportPdfPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.TopProductsReportExcelPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.TopProductsReportPdfPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_invoice_pdf.use_case.GenerateInvoicePdfUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_invoice_pdf.services.GenerateInvoicePdfUseCaseImpl;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_invoices_report_pdf.use_case.GenerateInvoicesReportPdfUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_invoices_report_pdf.services.GenerateInvoicesReportPdfUseCaseImpl;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_sales_report_excel.use_case.GenerateSalesReportExcelUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_sales_report_excel.services.GenerateSalesReportExcelUseCaseImpl;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_sales_report_pdf.use_case.GenerateSalesReportPdfUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_sales_report_pdf.services.GenerateSalesReportPdfUseCaseImpl;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_top_products_report_excel.use_case.GenerateTopProductsReportExcelUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_top_products_report_excel.services.GenerateTopProductsReportExcelUseCaseImpl;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_top_products_report_pdf.use_case.GenerateTopProductsReportPdfUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_top_products_report_pdf.services.GenerateTopProductsReportPdfUseCaseImpl;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.excel.SalesReportExcelGenerator;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.excel.TopProductsReportExcelGenerator;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.pdf.InvoicePdfGenerator;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.pdf.InvoicesReportPdfGenerator;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.pdf.SalesReportPdfGenerator;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.pdf.TopProductsReportPdfGenerator;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.persistence.adapters.SalesReportQueryAdapter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.persistence.adapters.TopProductsReportQueryAdapter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.persistence.repositories.SalesReportJpaRepository;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.persistence.repositories.TopProductsReportJpaRepository;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.InvoiceReportQueryGateway;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportQueryGateway;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.TopProductsReportQueryGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InvoicesReportConfig {

    @Bean
    public InvoicePdfPort invoicePdfPort(PdfBranding branding,
            CompanyFeatureFlags flags) {
        return new InvoicePdfGenerator(branding, flags);
    }

    @Bean
    public InvoicesReportPdfPort invoicesReportPdfPort(PdfBranding branding) {
        return new InvoicesReportPdfGenerator(branding);
    }

    @Bean
    public GenerateInvoicePdfUseCase generateInvoicePdfUseCase(
            InvoiceReportQueryGateway query, InvoicePdfPort invoicePdfPort) {
        return new GenerateInvoicePdfUseCaseImpl(query, invoicePdfPort);
    }

    @Bean
    public GenerateInvoicesReportPdfUseCase generateInvoicesReportPdfUseCase(
            InvoiceReportQueryGateway query,
            InvoicesReportPdfPort invoicesReportPdfPort) {
        return new GenerateInvoicesReportPdfUseCaseImpl(query,
                invoicesReportPdfPort);
    }

    @Bean
    public SalesReportQueryGateway salesReportQueryGateway(
            SalesReportJpaRepository repository) {
        return new SalesReportQueryAdapter(repository);
    }

    @Bean
    public SalesReportPdfPort salesReportPdfPort(PdfBranding branding,
            CompanyFeatureFlags flags) {
        return new SalesReportPdfGenerator(branding, flags);
    }

    @Bean
    public SalesReportExcelPort salesReportExcelPort(
            CompanyFeatureFlags flags) {
        return new SalesReportExcelGenerator(flags);
    }

    @Bean
    public GenerateSalesReportPdfUseCase generateSalesReportPdfUseCase(
            SalesReportQueryGateway query, SalesReportPdfPort pdfPort) {
        return new GenerateSalesReportPdfUseCaseImpl(query, pdfPort);
    }

    @Bean
    public GenerateSalesReportExcelUseCase generateSalesReportExcelUseCase(
            SalesReportQueryGateway query, SalesReportExcelPort excelPort) {
        return new GenerateSalesReportExcelUseCaseImpl(query, excelPort);
    }

    @Bean
    public TopProductsReportQueryGateway topProductsReportQueryGateway(
            TopProductsReportJpaRepository repository) {
        return new TopProductsReportQueryAdapter(repository);
    }

    @Bean
    public TopProductsReportPdfPort topProductsReportPdfPort(
            PdfBranding branding, CompanyFeatureFlags flags) {
        return new TopProductsReportPdfGenerator(branding, flags);
    }

    @Bean
    public TopProductsReportExcelPort topProductsReportExcelPort(
            CompanyFeatureFlags flags) {
        return new TopProductsReportExcelGenerator(flags);
    }

    @Bean
    public GenerateTopProductsReportPdfUseCase generateTopProductsReportPdfUseCase(
            TopProductsReportQueryGateway query,
            TopProductsReportPdfPort pdfPort) {
        return new GenerateTopProductsReportPdfUseCaseImpl(query, pdfPort);
    }

    @Bean
    public GenerateTopProductsReportExcelUseCase generateTopProductsReportExcelUseCase(
            TopProductsReportQueryGateway query,
            TopProductsReportExcelPort excelPort) {
        return new GenerateTopProductsReportExcelUseCaseImpl(query, excelPort);
    }
}
