package com.finance.imports;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CsvStatementImporter {

    private final LedgerWriter ledgerWriter;
    private final ImportAuditLog auditLog;

    public CsvStatementImporter(LedgerWriter ledgerWriter, ImportAuditLog auditLog) {
        this.ledgerWriter = ledgerWriter;
        this.auditLog = auditLog;
    }

    public ImportResult importContent(String content) {
        auditLog.record("CSV open");
        List<StatementRow> parsed = parseRows(content);
        auditLog.record("CSV parsed rows=" + parsed.size());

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

        auditLog.record("CSV done accepted=" + accepted + " rejected=" + rejected);
        return new ImportResult(accepted, rejected, reasons);
    }

    private List<StatementRow> parseRows(String content) {
        List<StatementRow> rows = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return rows;
        }
        String[] lines = content.split("\\R");
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("externalId")) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < 5) {
                rows.add(new StatementRow(null, null, null, null, "malformed"));
                continue;
            }
            BigDecimal amount = null;
            try {
                amount = new BigDecimal(parts[2].trim());
            } catch (NumberFormatException ignored) {
                // Invalid amount is caught later in validation.
            }
            rows.add(new StatementRow(
                    emptyToNull(parts[0]),
                    emptyToNull(parts[1]),
                    amount,
                    emptyToNull(parts[3]),
                    parts[4].trim()));
        }
        return rows;
    }

    private String validate(StatementRow row) {
        if (row.getExternalId() == null || row.getExternalId().isBlank()) {
            return "CSV missing externalId";
        }
        if (row.getBookingDate() == null || row.getBookingDate().isBlank()) {
            return "CSV missing bookingDate for " + row.getExternalId();
        }
        if (row.getAmount() == null) {
            return "CSV invalid amount for " + row.getExternalId();
        }
        if (row.getCurrency() == null || row.getCurrency().isBlank()) {
            return "CSV missing currency for " + row.getExternalId();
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
