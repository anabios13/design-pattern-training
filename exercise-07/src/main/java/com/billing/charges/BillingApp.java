package com.billing.charges;

public final class BillingApp {
    private BillingApp() {
    }

    public static OneTimeChargeService oneTimeWithAcme(AcmePaySdk sdk) {
        return new OneTimeChargeService(sdk);
    }

    public static SubscriptionBillingService subscriptionsWithAcme(AcmePaySdk sdk) {
        return new SubscriptionBillingService(sdk);
    }
}
