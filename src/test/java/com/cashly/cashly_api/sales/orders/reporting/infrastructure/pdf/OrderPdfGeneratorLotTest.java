package com.cashly.cashly_api.sales.orders.reporting.infrastructure.pdf;

import com.cashly.cashly_api.sales.orders.reporting.application.dto.model.OrderReportData;
import com.cashly.cashly_api.shared.domain.services.CompanyFeatureFlags;
import com.cashly.cashly_api.shared.domain.valueobjects.UnitOfMeasure;
import com.cashly.cashly_api.shared.infrastructure.pdf.PdfBranding;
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

@DisplayName("OrderPdfGenerator wording")
class OrderPdfGeneratorLotTest {

    @Test
    void renders_order_wording_in_spanish() throws Exception {
        String text = extractText(new OrderPdfGenerator()
                .generatePdf(order()));

        assertThat(text).contains("Pedido N: ORD-2026-00114");
        assertThat(text).contains("DETALLE DEL PEDIDO");
        assertThat(text).contains("Coffee bulk bag (Bolsa x 10)");
        assertThat(text).contains("2,00 Bolsa (20,00");
    }

    @Test
    void renders_order_wording_in_english() throws Exception {
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        try {
            String text = extractText(new OrderPdfGenerator()
                    .generatePdf(order()));

            assertThat(text).contains("Order No.: ORD-2026-00114");
            assertThat(text).contains("ORDER DETAILS");
            assertThat(text).contains("Coffee bulk bag (Bag x 10)");
            assertThat(text).contains("2.00 Bag (20.00");
        } finally {
            LocaleContextHolder.resetLocaleContext();
        }
    }

    @Test
    void hides_lot_details_when_sell_by_lot_disabled() throws Exception {
        CompanyFeatureFlags flags = new CompanyFeatureFlags() {
            @Override
            public boolean unitsEnabled() {
                return true;
            }

            @Override
            public boolean isUnitEnabled(UnitOfMeasure unit) {
                return true;
            }

            @Override
            public boolean sellByLotEnabled() {
                return false;
            }
        };

        String text = extractText(new OrderPdfGenerator(new PdfBranding(),
                flags).generatePdf(order()));

        assertThat(text).contains("Coffee bulk bag");
        assertThat(text).doesNotContain("Bolsa x 10");
        assertThat(text).doesNotContain("Bolsa (");
    }

    private OrderReportData order() {
        return new OrderReportData(UUID.randomUUID(), "ORD-2026-00114",
                "Ana Perez", "V-10000002-2", "CONFIRMED", null, null,
                LocalDateTime.now(), new BigDecimal("90.00"),
                List.of(new OrderReportData.Line("PRD-0009",
                        "Coffee bulk bag", new BigDecimal("2"),
                        new BigDecimal("45.00"), new BigDecimal("90.00"), true,
                        "BAG", 10, new BigDecimal("20"))));
    }

    private String extractText(byte[] pdf) throws Exception {
        try (PdfDocument document = new PdfDocument(
                new PdfReader(new ByteArrayInputStream(pdf)))) {
            return PdfTextExtractor.getTextFromPage(document.getPage(1));
        }
    }
}
