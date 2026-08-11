package com.bank.screening;

import java.math.BigDecimal;

public final class ScreeningWorkbench {
    private final CreditScreeningService screeningService;
    private final IdentityBureauClient identityBureauClient;
    private final IncomeVerifier incomeVerifier;
    private final FraudBlacklist fraudBlacklist;
    private final EmploymentRegistry employmentRegistry;
    private final SanctionsList sanctionsList;

    public ScreeningWorkbench(
            CreditScreeningService screeningService,
            IdentityBureauClient identityBureauClient,
            IncomeVerifier incomeVerifier,
            FraudBlacklist fraudBlacklist,
            EmploymentRegistry employmentRegistry,
            SanctionsList sanctionsList
    ) {
        this.screeningService = screeningService;
        this.identityBureauClient = identityBureauClient;
        this.incomeVerifier = incomeVerifier;
        this.fraudBlacklist = fraudBlacklist;
        this.employmentRegistry = employmentRegistry;
        this.sanctionsList = sanctionsList;
    }

    public void seedBaselineData() {
        identityBureauClient.registerVerified("NID-100", "Anna Kowalski");
        identityBureauClient.registerVerified("NID-200", "Boris Novak");
        identityBureauClient.registerVerified("NID-300", "Clara Meyer");
        identityBureauClient.registerVerified("NID-SOFT", "Soft Match");
        identityBureauClient.registerSoftMatch("NID-SOFT");

        incomeVerifier.putBureauIncome("APP-100", new BigDecimal("4600.00"));
        incomeVerifier.putBureauIncome("APP-200", new BigDecimal("2300.00"));
        incomeVerifier.putBureauIncome("APP-300", new BigDecimal("1700.00"));

        employmentRegistry.registerEmployer("EMP-ACME", "Acme Corp", true, 85);
        employmentRegistry.registerEmployer("EMP-BETA", "Beta LLC", true, 55);
        employmentRegistry.registerEmployer("EMP-DEAD", "Dead Co", false, 20);
        employmentRegistry.registerEmployer("EMP-WEAK", "Weak Co", true, 30);

        sanctionsList.markElevatedRisk("TR");
        sanctionsList.sanctionCountry("XX");
    }

    public ScreeningResult evaluate(LoanApplication application) {
        return screeningService.screen(application);
    }

    public FraudBlacklist fraudBlacklist() {
        return fraudBlacklist;
    }

    public IdentityBureauClient identityBureauClient() {
        return identityBureauClient;
    }

    public IncomeVerifier incomeVerifier() {
        return incomeVerifier;
    }
}
