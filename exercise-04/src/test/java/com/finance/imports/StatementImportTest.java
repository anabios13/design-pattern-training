package com.finance.imports;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatementImportTest {

    private LedgerWriter ledgerWriter;
    private ImportAuditLog auditLog;
    private ImportCoordinator coordinator;

    @BeforeEach
    void setUp() {
        ledgerWriter = new LedgerWriter();
        auditLog = new ImportAuditLog();
        coordinator = new ImportCoordinator(ledgerWriter, auditLog);
    }

    @Test
    void importsCsvStatements() {
        String csv = """
                externalId,bookingDate,amount,currency,description
                C1,2026-01-10,100.50,usd,Salary
                C2,2026-01-11,abc,eur,Broken
                C3,2026-01-12,-20.00,eur,Refund
                """;

        ImportResult result = coordinator.importFile("bank.csv", csv);

        assertEquals(2, result.getAcceptedCount());
        assertEquals(1, result.getRejectedCount());
        assertEquals(2, ledgerWriter.entries().size());
        assertEquals("USD", ledgerWriter.entries().get(0).getCurrency());
        assertEquals(new BigDecimal("100.50"), ledgerWriter.entries().get(0).getAmount());
        assertEquals("EUR", ledgerWriter.entries().get(1).getCurrency());
        assertTrue(auditLog.entries().stream().anyMatch(e -> e.contains("CSV done")));
    }

    @Test
    void importsXmlStatements() {
        String xml = """
                <statement>
                  <row id="X1" date="2026-02-01" amount="15.00" currency="pln" desc="Fee"/>
                  <row id="" date="2026-02-02" amount="10.00" currency="pln" desc="Bad"/>
                  <row id="X2" date="2026-02-03" amount="7.25" currency="usd" desc="Topup"/>
                </statement>
                """;

        ImportResult result = coordinator.importFile("feed.xml", xml);

        assertEquals(2, result.getAcceptedCount());
        assertEquals(1, result.getRejectedCount());
        assertEquals(2, ledgerWriter.entries().size());
        assertEquals("PLN", ledgerWriter.entries().get(0).getCurrency());
        assertEquals("X2", ledgerWriter.entries().get(1).getExternalId());
        assertTrue(auditLog.entries().stream().anyMatch(e -> e.startsWith("XML open")));
    }

    @Test
    void importsFixedWidthStatements() {
        String fixed = """
                FW0000012026-03-01       42.10USDOffice rent
                FW0000022026-03-02         badEURBroken amt
                FW0000032026-03-03      -12.00eurCafe
                """;

        ImportResult result = coordinator.importFile("ledger.fw", fixed);

        assertEquals(2, result.getAcceptedCount());
        assertEquals(1, result.getRejectedCount());
        assertEquals(2, ledgerWriter.entries().size());
        assertEquals(new BigDecimal("42.10"), ledgerWriter.entries().get(0).getAmount());
        assertEquals("EUR", ledgerWriter.entries().get(1).getCurrency());
        assertTrue(auditLog.entries().stream().anyMatch(e -> e.contains("FIXED done")));
    }

    @Test
    void rejectsUnsupportedExtension() {
        assertThrows(IllegalArgumentException.class,
                () -> coordinator.importFile("notes.json", "{}"));
    }

    @Test
    void csvRejectsMissingCurrency() {
        String csv = """
                externalId,bookingDate,amount,currency,description
                C9,2026-01-10,10.00,,No currency
                """;

        ImportResult result = coordinator.importFile("bank.csv", csv);

        assertEquals(0, result.getAcceptedCount());
        assertEquals(1, result.getRejectedCount());
        assertTrue(result.getRejectionReasons().get(0).contains("currency"));
        assertEquals(0, ledgerWriter.entries().size());
    }
}
