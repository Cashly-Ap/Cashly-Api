package com.cashly.cashly_api.sales.invoices.invoices.reporting.infrastructure.pdf;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.InvoiceReportData;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("InvoicePdfGenerator lot rendering")
class InvoicePdfGeneratorLotTest {

    @Test
    void renders_lot_description_and_base_quantity() throws Exception {
        InvoiceReportData invoice = new InvoiceReportData(UUID.randomUUID(),
                "INV-2026-00119", "Ana Pérez", "V-10000002-2", null, "DRAFT",
                null, null, LocalDateTime.now(), new BigDecimal("72.00"),
                "CREDIT", new BigDecimal("72.00"),
                List.of(new InvoiceReportData.Line("PRD-0003",
                        "Breakfast bundle", new BigDecimal("3"),
                        new BigDecimal("24.00"), new BigDecimal("72.00"), true,
                        "BOX", 3, new BigDecimal("9"))));

        byte[] pdf = new InvoicePdfGenerator().generatePdf(invoice);
        String text = extractText(pdf);

        assertThat(text).contains("Breakfast bundle (Caja x 3)");
        assertThat(text).contains("3,00 Caja (9,00 u)");
    }

    @Test
    void renders_lot_labels_in_english() throws Exception {
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        try {
            InvoiceReportData invoice = new InvoiceReportData(
                    UUID.randomUUID(), "INV-2026-00119", "Ana Perez",
                    "V-10000002-2", null, "DRAFT", null, null,
                    LocalDateTime.now(), new BigDecimal("72.00"), "CREDIT",
                    new BigDecimal("72.00"),
                    List.of(new InvoiceReportData.Line("PRD-0003",
                            "Breakfast bundle", new BigDecimal("3"),
                            new BigDecimal("24.00"), new BigDecimal("72.00"),
                            true, "BOX", 3, new BigDecimal("9"))));

            String text = extractText(new InvoicePdfGenerator()
                    .generatePdf(invoice));

            assertThat(text).contains("Breakfast bundle (Box x 3)");
            assertThat(text).contains("3.00 Box (9.00 u)");
        } finally {
            LocaleContextHolder.resetLocaleContext();
        }
    }

    private String extractText(byte[] pdf) throws Exception {
        try (PdfDocument document = new PdfDocument(
                new PdfReader(new ByteArrayInputStream(pdf)))) {
            return PdfTextExtractor.getTextFromPage(document.getPage(1));
        }
    }
}
