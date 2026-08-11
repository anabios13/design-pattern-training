package com.finance.imports;

public class ImportCoordinator {

    private final LedgerWriter ledgerWriter;
    private final ImportAuditLog auditLog;

    public ImportCoordinator(LedgerWriter ledgerWriter, ImportAuditLog auditLog) {
        this.ledgerWriter = ledgerWriter;
        this.auditLog = auditLog;
    }

    public ImportResult importFile(String fileName, String content) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name is required");
        }
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".csv")) {
            return new CsvStatementImporter(ledgerWriter, auditLog).importContent(content);
        }
        if (lower.endsWith(".xml")) {
            return new XmlStatementImporter(ledgerWriter, auditLog).importContent(content);
        }
        if (lower.endsWith(".txt") || lower.endsWith(".fw")) {
            return new FixedWidthStatementImporter(ledgerWriter, auditLog).importContent(content);
        }
        throw new IllegalArgumentException("Unsupported statement format: " + fileName);
    }
}
