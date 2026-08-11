package com.bank.screening;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class CreditScreeningService {
    private final IdentityBureauClient identityBureauClient;
    private final IncomeVerifier incomeVerifier;
    private final DebtRatioCalculator debtRatioCalculator;
    private final FraudBlacklist fraudBlacklist;
    private final EmploymentRegistry employmentRegistry;
    private final SanctionsList sanctionsList;
    private final ProductPolicyCatalog productPolicyCatalog;
    private final ScreeningAuditJournal auditJournal;

    public CreditScreeningService(
            IdentityBureauClient identityBureauClient,
            IncomeVerifier incomeVerifier,
            DebtRatioCalculator debtRatioCalculator,
            FraudBlacklist fraudBlacklist,
            EmploymentRegistry employmentRegistry,
            SanctionsList sanctionsList,
            ProductPolicyCatalog productPolicyCatalog,
            ScreeningAuditJournal auditJournal
    ) {
        this.identityBureauClient = identityBureauClient;
        this.incomeVerifier = incomeVerifier;
        this.debtRatioCalculator = debtRatioCalculator;
        this.fraudBlacklist = fraudBlacklist;
        this.employmentRegistry = employmentRegistry;
        this.sanctionsList = sanctionsList;
        this.productPolicyCatalog = productPolicyCatalog;
        this.auditJournal = auditJournal;
    }

    public ScreeningResult screen(LoanApplication application) {
        List<String> reasons = new ArrayList<>();
        List<String> passed = new ArrayList<>();
        ProductType product = application.getProductType();

        if (application.getRequestedAmount().compareTo(BigDecimal.ZERO) <= 0) {
            reasons.add("AMOUNT:requested amount must be positive");
            auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
            return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
        }

        if (application.getRequestedAmount().compareTo(productPolicyCatalog.maxAmount(product)) > 0) {
            reasons.add("AMOUNT:exceeds product maximum");
            auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
            return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
        }

        // identity
        if (!application.isIdentityDocumentsPresent()) {
            reasons.add("IDENTITY:documents missing");
            auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
            return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
        } else {
            if (!identityBureauClient.isVerified(application.getNationalId())) {
                if (productPolicyCatalog.strictIdentityForProduct(product)) {
                    reasons.add("IDENTITY:bureau verification failed");
                    auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
                    return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
                } else if (identityBureauClient.isSoftMatch(application.getNationalId())) {
                    reasons.add("IDENTITY:soft match requires analyst");
                    auditJournal.record(application.getApplicationId(), "MANUAL_REVIEW", reasons);
                    return new ScreeningResult(application.getApplicationId(), ScreeningDecision.MANUAL_REVIEW, reasons, passed);
                } else {
                    reasons.add("IDENTITY:bureau verification failed");
                    auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
                    return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
                }
            } else {
                if (!identityBureauClient.nameMatches(application.getNationalId(), application.getFullName())) {
                    reasons.add("IDENTITY:name mismatch");
                    auditJournal.record(application.getApplicationId(), "MANUAL_REVIEW", reasons);
                    return new ScreeningResult(application.getApplicationId(), ScreeningDecision.MANUAL_REVIEW, reasons, passed);
                } else {
                    passed.add("IDENTITY");
                }
            }
        }

        // income
        BigDecimal verifiedIncome = incomeVerifier.resolveVerifiedIncome(application);
        if (!incomeVerifier.meetsMinimum(verifiedIncome, product)) {
            reasons.add("INCOME:below product minimum");
            auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
            return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
        } else {
            if (incomeVerifier.isBorderline(verifiedIncome, product) && product == ProductType.MORTGAGE) {
                reasons.add("INCOME:borderline for mortgage");
                auditJournal.record(application.getApplicationId(), "MANUAL_REVIEW", reasons);
                return new ScreeningResult(application.getApplicationId(), ScreeningDecision.MANUAL_REVIEW, reasons, passed);
            } else {
                passed.add("INCOME");
            }
        }

        // debt ratio
        BigDecimal ratio = debtRatioCalculator.calculateRatio(
                application.getExistingMonthlyDebt(),
                verifiedIncome,
                application.getRequestedAmount(),
                product
        );
        if (debtRatioCalculator.exceedsHardLimit(ratio, product)) {
            reasons.add("DEBT:ratio exceeds hard limit");
            auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
            return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
        } else {
            if (debtRatioCalculator.inReviewBand(ratio, product)) {
                reasons.add("DEBT:ratio in review band");
                auditJournal.record(application.getApplicationId(), "MANUAL_REVIEW", reasons);
                return new ScreeningResult(application.getApplicationId(), ScreeningDecision.MANUAL_REVIEW, reasons, passed);
            } else {
                passed.add("DEBT");
            }
        }

        // fraud
        if (fraudBlacklist.isBlocked(application)) {
            reasons.add("FRAUD:applicant on blacklist");
            auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
            return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
        } else {
            if (fraudBlacklist.isOnWatchlist(application)) {
                if (product == ProductType.CREDIT_CARD) {
                    // Для карт watchlist всегда уходит на ручной разбор.
                    reasons.add("FRAUD:watchlist hit");
                    auditJournal.record(application.getApplicationId(), "MANUAL_REVIEW", reasons);
                    return new ScreeningResult(application.getApplicationId(), ScreeningDecision.MANUAL_REVIEW, reasons, passed);
                } else if (product == ProductType.MORTGAGE) {
                    reasons.add("FRAUD:watchlist hit");
                    auditJournal.record(application.getApplicationId(), "MANUAL_REVIEW", reasons);
                    return new ScreeningResult(application.getApplicationId(), ScreeningDecision.MANUAL_REVIEW, reasons, passed);
                } else {
                    // PERSONAL_LOAN: watchlist alone не стопает, но фиксируется.
                    passed.add("FRAUD");
                    reasons.add("FRAUD:watchlist noted");
                }
            } else {
                passed.add("FRAUD");
            }
        }

        // employment — optional for credit cards
        if (productPolicyCatalog.requiresEmploymentCheck(product)) {
            if (application.getEmployerCode() == null || application.getEmployerCode().isBlank()) {
                reasons.add("EMPLOYMENT:employer missing");
                auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
                return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
            } else if (!employmentRegistry.isKnownEmployer(application.getEmployerCode())) {
                reasons.add("EMPLOYMENT:unknown employer");
                auditJournal.record(application.getApplicationId(), "MANUAL_REVIEW", reasons);
                return new ScreeningResult(application.getApplicationId(), ScreeningDecision.MANUAL_REVIEW, reasons, passed);
            } else if (!employmentRegistry.isActiveEmployer(application.getEmployerCode())) {
                reasons.add("EMPLOYMENT:inactive employer");
                auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
                return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
            } else if (!employmentRegistry.meetsStability(application, product)) {
                reasons.add("EMPLOYMENT:insufficient tenure");
                auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
                return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
            } else {
                int reputation = employmentRegistry.reputationScore(application.getEmployerCode());
                if (reputation < productPolicyCatalog.minEmployerReputation(product)) {
                    reasons.add("EMPLOYMENT:employer reputation low");
                    auditJournal.record(application.getApplicationId(), "MANUAL_REVIEW", reasons);
                    return new ScreeningResult(application.getApplicationId(), ScreeningDecision.MANUAL_REVIEW, reasons, passed);
                } else {
                    passed.add("EMPLOYMENT");
                }
            }
        } else {
            passed.add("EMPLOYMENT_SKIPPED");
        }

        // sanctions
        if (productPolicyCatalog.requiresSanctionsCheck(product)) {
            if (sanctionsList.isSanctioned(application.getCountryCode())) {
                reasons.add("SANCTIONS:country sanctioned");
                auditJournal.record(application.getApplicationId(), "REJECTED", reasons);
                return new ScreeningResult(application.getApplicationId(), ScreeningDecision.REJECTED, reasons, passed);
            } else if (sanctionsList.isElevatedRisk(application.getCountryCode())) {
                if (product == ProductType.MORTGAGE || product == ProductType.PERSONAL_LOAN) {
                    reasons.add("SANCTIONS:elevated risk country");
                    auditJournal.record(application.getApplicationId(), "MANUAL_REVIEW", reasons);
                    return new ScreeningResult(application.getApplicationId(), ScreeningDecision.MANUAL_REVIEW, reasons, passed);
                } else {
                    // CREDIT_CARD: elevated risk допускается автоматически при остальных зелёных шагах.
                    passed.add("SANCTIONS");
                }
            } else {
                passed.add("SANCTIONS");
            }
        }

        auditJournal.record(application.getApplicationId(), "APPROVED", reasons);
        return new ScreeningResult(application.getApplicationId(), ScreeningDecision.APPROVED, reasons, passed);
    }
}
