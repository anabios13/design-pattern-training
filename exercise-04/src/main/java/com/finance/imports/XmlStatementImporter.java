package com.finance.imports;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class XmlStatementImporter {

    private static final Pattern ROW_PATTERN = Pattern.compile(
            "<row\\s+id=\"([^\"]*)\"\\s+date=\"([^\"]*)\"\\s+amount=\"([^\"]*)\"\\s+currency=\"([^\"]*)\"\\s+desc=\"([^\"]*)\"\\s*/>");

    private final LedgerWriter ledgerWriter;
    private final ImportAuditLog auditLog;

    public XmlStatementImporter(LedgerWriter ledgerWriter, ImportAuditLog auditLog) {
        this.ledgerWriter = ledgerWriter;
        this.auditLog = auditLog;
    }

    public ImportResult importContent(String content) {
        auditLog.record("XML open");
        List<StatementRow> parsed = parseRows(content);
        auditLog.record("XML parsed rows=" + parsed.size());

        int accepted = 0;
        int rejected = 0;
        List<String> reasons = new ArrayList<>();

        for (StatementRow row : parsed) {
            String validationError = validate(row);
            if (validationError != null) {
                rejected++;
                reasons.add(validationError);
                continue;
            }
            StatementRow normalized = normalizeCurrency(row);
            ledgerWriter.persist(normalized);
            accepted++;
        }

        auditLog.record("XML done accepted=" + accepted + " rejected=" + rejected);
        return new ImportResult(accepted, rejected, reasons);
    }

    private List<StatementRow> parseRows(String content) {
        List<StatementRow> rows = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return rows;
        }
        Matcher matcher = ROW_PATTERN.matcher(content);
        while (matcher.find()) {
            BigDecimal amount = null;
            try {
                amount = new BigDecimal(matcher.group(3).trim());
            } catch (NumberFormatException ignored) {
                // Invalid amount is caught later in validation.
            }
            rows.add(new StatementRow(
                    emptyToNull(matcher.group(1)),
                    emptyToNull(matcher.group(2)),
                    amount,
                    emptyToNull(matcher.group(4)),
                    matcher.group(5).trim()));
        }
        return rows;
    }

    private String validate(StatementRow row) {
        if (row.getExternalId() == null || row.getExternalId().isBlank()) {
            return "XML missing externalId";
        }
        if (row.getBookingDate() == null || row.getBookingDate().isBlank()) {
            return "XML missing bookingDate for " + row.getExternalId();
        }
        if (row.getAmount() == null) {
            return "XML invalid amount for " + row.getExternalId();
        }
        if (row.getCurrency() == null || row.getCurrency().isBlank()) {
            return "XML missing currency for " + row.getExternalId();
        }
        return null;
    }

    private StatementRow normalizeCurrency(StatementRow row) {
        return row.withCurrency(row.getCurrency().trim().toUpperCase());
    }

    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
