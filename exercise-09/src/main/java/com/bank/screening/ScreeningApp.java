package com.bank.screening;

public final class ScreeningApp {
    private ScreeningApp() {
    }

    public static ScreeningWorkbench createDefaultWorkbench() {
        IdentityBureauClient identity = new IdentityBureauClient();
        IncomeVerifier income = new IncomeVerifier();
        DebtRatioCalculator debt = new DebtRatioCalculator();
        FraudBlacklist fraud = new FraudBlacklist();
        EmploymentRegistry employment = new EmploymentRegistry();
        SanctionsList sanctions = new SanctionsList();
        ProductPolicyCatalog policies = new ProductPolicyCatalog();
        ScreeningAuditJournal journal = new ScreeningAuditJournal();
        CreditScreeningService service = new CreditScreeningService(
                identity, income, debt, fraud, employment, sanctions, policies, journal
        );
        ScreeningWorkbench workbench = new ScreeningWorkbench(
                service, identity, income, fraud, employment, sanctions
        );
        workbench.seedBaselineData();
        return workbench;
    }

    public static void main(String[] args) {
        ScreeningWorkbench workbench = createDefaultWorkbench();
        ScreeningResult result = workbench.evaluate(ApplicationFixtures.solidMortgage("LA-DEMO"));
        System.out.println(result.getDecision() + " " + result.getReasons());
    }
}
