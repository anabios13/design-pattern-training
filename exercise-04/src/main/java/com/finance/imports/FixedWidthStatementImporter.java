package com.finance.imports;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class FixedWidthStatementImporter {

    // Positions: id(1-8), date(9-18), amount(19-30), currency(31-33), description(34-60)
    private static final int ID_END = 8;
    private static final int DATE_END = 18;
    private static final int AMOUNT_END = 30;
    private static final int CURRENCY_END = 33;
    private static final int MIN_LENGTH = 33;

    private final LedgerWriter ledgerWriter;
    private final ImportAuditLog auditLog;

    public FixedWidthStatementImporter(LedgerWriter ledgerWriter, ImportAuditLog auditLog) {
        this.ledgerWriter = ledgerWriter;
        this.auditLog = auditLog;
    }

    public ImportResult importContent(String content) {
        auditLog.record("FIXED open");
        List<StatementRow> parsed = parseRows(content);
        auditLog.record("FIXED parsed rows=" + parsed.size());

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

        auditLog.record("FIXED done accepted=" + accepted + " rejected=" + rejected);
        return new ImportResult(accepted, rejected, reasons);
    }

    private List<StatementRow> parseRows(String content) {
        List<StatementRow> rows = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return rows;
        }
        String[] lines = content.split("\\R");
        for (String rawLine : lines) {
            if (rawLine.isBlank()) {
                continue;
            }
            String line = padRight(rawLine, 60);
            if (rawLine.trim().length() < MIN_LENGTH) {
                rows.add(new StatementRow(null, null, null, null, "malformed"));
                continue;
            }
            String id = slice(line, 0, ID_END).trim();
            String date = slice(line, ID_END, DATE_END).trim();
            String amountRaw = slice(line, DATE_END, AMOUNT_END).trim();
            String currency = slice(line, AMOUNT_END, CURRENCY_END).trim();
            String description = slice(line, CURRENCY_END, line.length()).trim();

            BigDecimal amount = null;
            try {
                amount = new BigDecimal(amountRaw);
            } catch (NumberFormatException ignored) {
                // Invalid amount is caught later in validation.
            }
            rows.add(new StatementRow(
                    emptyToNull(id),
                    emptyToNull(date),
                    amount,
                    emptyToNull(currency),
                    description));
        }
        return rows;
    }

    private String validate(StatementRow row) {
        if (row.getExternalId() == null || row.getExternalId().isBlank()) {
            return "FIXED missing externalId";
        }
        if (row.getBookingDate() == null || row.getBookingDate().isBlank()) {
            return "FIXED missing bookingDate for " + row.getExternalId();
        }
        if (row.getAmount() == null) {
            return "FIXED invalid amount for " + row.getExternalId();
        }
        if (row.getCurrency() == null || row.getCurrency().isBlank()) {
            return "FIXED missing currency for " + row.getExternalId();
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

    private String slice(String value, int start, int end) {
        return value.substring(start, Math.min(end, value.length()));
    }

    private String padRight(String value, int length) {
        if (value.length() >= length) {
            return value;
        }
        StringBuilder sb = new StringBuilder(value);
        while (sb.length() < length) {
            sb.append(' ');
        }
        return sb.toString();
    }
}
