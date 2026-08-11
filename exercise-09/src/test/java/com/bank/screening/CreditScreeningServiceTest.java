package com.bank.screening;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreditScreeningServiceTest {
    private ScreeningWorkbench workbench;

    @BeforeEach
    void setUp() {
        workbench = ScreeningApp.createDefaultWorkbench();
    }

    @Test
    void approvesSolidMortgageHappyPath() {
        ScreeningResult result = workbench.evaluate(ApplicationFixtures.solidMortgage("LA-M-OK"));
        assertEquals(ScreeningDecision.APPROVED, result.getDecision());
        assertTrue(result.getPassedChecks().contains("IDENTITY"));
        assertTrue(result.getPassedChecks().contains("INCOME"));
        assertTrue(result.getPassedChecks().contains("DEBT"));
        assertTrue(result.getPassedChecks().contains("FRAUD"));
        assertTrue(result.getPassedChecks().contains("EMPLOYMENT"));
        assertTrue(result.getPassedChecks().contains("SANCTIONS"));
    }

    @Test
    void approvesSolidPersonalLoanHappyPath() {
        ScreeningResult result = workbench.evaluate(ApplicationFixtures.solidPersonal("LA-P-OK"));
        assertEquals(ScreeningDecision.APPROVED, result.getDecision());
        assertTrue(result.getPassedChecks().contains("EMPLOYMENT"));
    }

    @Test
    void approvesCreditCardWithoutEmploymentCheck() {
        ScreeningResult result = workbench.evaluate(ApplicationFixtures.solidCard("LA-C-OK"));
        assertEquals(ScreeningDecision.APPROVED, result.getDecision());
        assertTrue(result.getPassedChecks().contains("EMPLOYMENT_SKIPPED"));
        assertTrue(result.getPassedChecks().contains("SANCTIONS"));
    }

    @Test
    void rejectsWhenIdentityDocumentsMissing() {
        LoanApplication app = new LoanApplication(
                "LA-ID-MISS",
                "APP-100",
                "Anna Kowalski",
                "NID-100",
                ProductType.PERSONAL_LOAN,
                new BigDecimal("5000.00"),
                new BigDecimal("2200.00"),
                new BigDecimal("100.00"),
                "EMP-BETA",
                18,
                "PL",
                false
        );
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.REJECTED, result.getDecision());
        assertTrue(result.hasReason("IDENTITY:documents missing"));
    }

    @Test
    void rejectsMortgageWhenBureauIdentityFails() {
        LoanApplication app = new LoanApplication(
                "LA-ID-FAIL",
                "APP-X",
                "Unknown Person",
                "NID-UNKNOWN",
                ProductType.MORTGAGE,
                new BigDecimal("100000.00"),
                new BigDecimal("4000.00"),
                new BigDecimal("200.00"),
                "EMP-ACME",
                30,
                "PL",
                true
        );
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.REJECTED, result.getDecision());
        assertTrue(result.hasReason("IDENTITY:bureau verification failed"));
    }

    @Test
    void rejectsWhenIncomeBelowMinimum() {
        LoanApplication app = new LoanApplication(
                "LA-INC-LOW",
                "APP-LOW",
                "Boris Novak",
                "NID-200",
                ProductType.PERSONAL_LOAN,
                new BigDecimal("4000.00"),
                new BigDecimal("500.00"),
                new BigDecimal("50.00"),
                "EMP-BETA",
                18,
                "PL",
                true
        );
        workbench.incomeVerifier().putBureauIncome("APP-LOW", new BigDecimal("500.00"));
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.REJECTED, result.getDecision());
        assertTrue(result.hasReason("INCOME:below product minimum"));
    }

    @Test
    void rejectsWhenDebtRatioExceedsHardLimit() {
        LoanApplication app = new LoanApplication(
                "LA-DEBT",
                "APP-200",
                "Boris Novak",
                "NID-200",
                ProductType.PERSONAL_LOAN,
                new BigDecimal("40000.00"),
                new BigDecimal("2200.00"),
                new BigDecimal("1800.00"),
                "EMP-BETA",
                18,
                "PL",
                true
        );
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.REJECTED, result.getDecision());
        assertTrue(result.hasReason("DEBT:ratio exceeds hard limit"));
    }

    @Test
    void rejectsWhenApplicantOnFraudBlacklist() {
        workbench.fraudBlacklist().blockApplicant("APP-200");
        ScreeningResult result = workbench.evaluate(ApplicationFixtures.solidPersonal("LA-FRAUD"));
        assertEquals(ScreeningDecision.REJECTED, result.getDecision());
        assertTrue(result.hasReason("FRAUD:applicant on blacklist"));
    }

    @Test
    void rejectsWhenEmploymentTenureTooShortForMortgage() {
        LoanApplication app = new LoanApplication(
                "LA-EMP-SHORT",
                "APP-100",
                "Anna Kowalski",
                "NID-100",
                ProductType.MORTGAGE,
                new BigDecimal("150000.00"),
                new BigDecimal("4500.00"),
                new BigDecimal("300.00"),
                "EMP-ACME",
                10,
                "PL",
                true
        );
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.REJECTED, result.getDecision());
        assertTrue(result.hasReason("EMPLOYMENT:insufficient tenure"));
    }

    @Test
    void rejectsWhenCountrySanctioned() {
        LoanApplication app = new LoanApplication(
                "LA-SAN",
                "APP-200",
                "Boris Novak",
                "NID-200",
                ProductType.PERSONAL_LOAN,
                new BigDecimal("5000.00"),
                new BigDecimal("2200.00"),
                new BigDecimal("100.00"),
                "EMP-BETA",
                18,
                "XX",
                true
        );
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.REJECTED, result.getDecision());
        assertTrue(result.hasReason("SANCTIONS:country sanctioned"));
    }

    @Test
    void sendsMortgageToManualReviewOnBorderlineIncome() {
        LoanApplication app = new LoanApplication(
                "LA-INC-BRD",
                "APP-BRD",
                "Anna Kowalski",
                "NID-100",
                ProductType.MORTGAGE,
                new BigDecimal("120000.00"),
                new BigDecimal("2600.00"),
                new BigDecimal("100.00"),
                "EMP-ACME",
                30,
                "PL",
                true
        );
        workbench.incomeVerifier().putBureauIncome("APP-BRD", new BigDecimal("2600.00"));
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.MANUAL_REVIEW, result.getDecision());
        assertTrue(result.hasReason("INCOME:borderline for mortgage"));
    }

    @Test
    void sendsToManualReviewOnDebtReviewBand() {
        LoanApplication app = new LoanApplication(
                "LA-DEBT-REV",
                "APP-200",
                "Boris Novak",
                "NID-200",
                ProductType.PERSONAL_LOAN,
                new BigDecimal("16667.00"),
                new BigDecimal("2200.00"),
                new BigDecimal("300.00"),
                "EMP-BETA",
                18,
                "PL",
                true
        );
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.MANUAL_REVIEW, result.getDecision());
        assertTrue(result.hasReason("DEBT:ratio in review band"));
    }

    @Test
    void creditCardElevatedRiskCountryStillApproves() {
        LoanApplication app = new LoanApplication(
                "LA-C-TR",
                "APP-300",
                "Clara Meyer",
                "NID-300",
                ProductType.CREDIT_CARD,
                new BigDecimal("2500.00"),
                new BigDecimal("1600.00"),
                new BigDecimal("40.00"),
                null,
                0,
                "TR",
                true
        );
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.APPROVED, result.getDecision());
        assertTrue(result.getPassedChecks().contains("SANCTIONS"));
    }

    @Test
    void personalLoanElevatedRiskCountryGoesToManualReview() {
        LoanApplication app = new LoanApplication(
                "LA-P-TR",
                "APP-200",
                "Boris Novak",
                "NID-200",
                ProductType.PERSONAL_LOAN,
                new BigDecimal("5000.00"),
                new BigDecimal("2200.00"),
                new BigDecimal("100.00"),
                "EMP-BETA",
                18,
                "TR",
                true
        );
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.MANUAL_REVIEW, result.getDecision());
        assertTrue(result.hasReason("SANCTIONS:elevated risk country"));
    }

    @Test
    void creditCardWatchlistGoesToManualReviewWhilePersonalNotesOnly() {
        workbench.fraudBlacklist().watchApplicant("APP-300");
        ScreeningResult card = workbench.evaluate(ApplicationFixtures.solidCard("LA-C-WATCH"));
        assertEquals(ScreeningDecision.MANUAL_REVIEW, card.getDecision());
        assertTrue(card.hasReason("FRAUD:watchlist hit"));

        workbench.fraudBlacklist().watchApplicant("APP-200");
        ScreeningResult personal = workbench.evaluate(ApplicationFixtures.solidPersonal("LA-P-WATCH"));
        assertEquals(ScreeningDecision.APPROVED, personal.getDecision());
        assertTrue(personal.hasReason("FRAUD:watchlist noted"));
    }

    @Test
    void rejectsAmountAboveProductMaximum() {
        LoanApplication app = new LoanApplication(
                "LA-MAX",
                "APP-300",
                "Clara Meyer",
                "NID-300",
                ProductType.CREDIT_CARD,
                new BigDecimal("20000.00"),
                new BigDecimal("1600.00"),
                new BigDecimal("40.00"),
                null,
                0,
                "DE",
                true
        );
        ScreeningResult result = workbench.evaluate(app);
        assertEquals(ScreeningDecision.REJECTED, result.getDecision());
        assertTrue(result.hasReason("AMOUNT:exceeds product maximum"));
    }
}
