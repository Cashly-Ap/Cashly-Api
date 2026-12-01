package com.cashly.cashly_api.finance.treasury.payables.reporting.infrastructure.pdf;

import com.cashly.cashly_api.finance.treasury.payables.application.ports.out.PayablesQueryGateway;
import com.cashly.cashly_api.finance.treasury.payables.application.ports.out.model.AccountsPayableRow;
import com.cashly.cashly_api.finance.treasury.payables.reporting.application.ports.out.AccountsPayableReportPdfPort;
import com.cashly.cashly_api.shared.infrastructure.pdf.FastTablePdfRenderer;
import com.cashly.cashly_api.shared.infrastructure.pdf.PdfBranding;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.layout.properties.TextAlignment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class AccountsPayablePdfGenerator
        implements AccountsPayableReportPdfPort {

    private static final DateTimeFormatter DATE = DateTimeFormatter
            .ofPattern("dd/MM/yyyy");

    private final PdfBranding branding;
    private final PayablesQueryGateway gateway;

    public AccountsPayablePdfGenerator(PdfBranding branding,
            PayablesQueryGateway gateway) {
        this.branding = branding;
        this.gateway = gateway;
    }

    @Override
    public byte[] generate(UUID supplierId, boolean overdueOnly) {
        List<AccountsPayableRow> rows = gateway
                .findAccountsPayableForReport(supplierId, overdueOnly);
        List<FastTablePdfRenderer.Column> columns = List.of(
                new FastTablePdfRenderer.Column("Proveedor", 3.6f,
                        TextAlignment.LEFT),
                new FastTablePdfRenderer.Column("RIF", 2.2f,
                        TextAlignment.CENTER),
                new FastTablePdfRenderer.Column("Límite crédito", 2.2f,
                        TextAlignment.RIGHT),
                new FastTablePdfRenderer.Column("Deuda", 2.2f,
                        TextAlignment.RIGHT),
                new FastTablePdfRenderer.Column("Crédito disponible", 2.2f,
                        TextAlignment.RIGHT),
                new FastTablePdfRenderer.Column("0-30", 1.6f,
                        TextAlignment.RIGHT),
                new FastTablePdfRenderer.Column("31-60", 1.6f,
                        TextAlignment.RIGHT),
                new FastTablePdfRenderer.Column("61-90", 1.6f,
                        TextAlignment.RIGHT),
                new FastTablePdfRenderer.Column("91-120", 1.6f,
                        TextAlignment.RIGHT),
                new FastTablePdfRenderer.Column("120+", 1.6f,
                        TextAlignment.RIGHT),
                new FastTablePdfRenderer.Column("Vence", 2.2f,
                        TextAlignment.CENTER));
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal overdue = BigDecimal.ZERO;
        int exceededCredit = 0;
        List<String[]> reportRows = new ArrayList<>(rows.size());
        for (AccountsPayableRow row : rows) {
            total = total.add(row.totalDebt());
            overdue = overdue.add(row.age0_30()).add(row.age31_60())
                    .add(row.age61_90()).add(row.age91_120())
                    .add(row.age120Plus());
            if (row.totalDebt().compareTo(BigDecimal.ZERO) > 0
                    && row.availableCredit()
                            .compareTo(BigDecimal.ZERO) <= 0) {
                exceededCredit++;
            }
            reportRows.add(new String[]{row.supplierName(),
                    row.rif() != null ? row.rif() : "-",
                    money(row.creditLimit()), money(row.totalDebt()),
                    money(row.availableCredit()), money(row.age0_30()),
                    money(row.age31_60()), money(row.age61_90()),
                    money(row.age91_120()), money(row.age120Plus()),
                    row.oldestDueDate() != null
                            ? row.oldestDueDate().format(DATE)
                            : "-"});
        }
        BigDecimal notYetDue = total.subtract(overdue).max(BigDecimal.ZERO);
        List<String> trailingLines = List.of(
                "Total por pagar: " + money(total),
                "Por vencer: " + money(notYetDue),
                "Vencidas: " + money(overdue),
                "Proveedores con crédito excedido: " + exceededCredit);
        return FastTablePdfRenderer.render(branding, PageSize.A4.rotate(),
                "Cuentas por Pagar",
                "Fecha: " + LocalDate.now().format(DATE), columns, reportRows,
                trailingLines, "Página ", " de ");
    }

    private String money(BigDecimal value) {
        return "$" + (value != null ? value : BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
