package com.saas.quotes;

import java.math.BigDecimal;

public class RenewalBot {

    private final QuoteValidator validator = new QuoteValidator();

    public SubscriptionQuote createRenewalQuote(
            String customerId,
            String planCode,
            int seats,
            BigDecimal seatUnitPrice,
            String currency,
            String taxRegion) {

        // Renewals keep the same plan, apply yearly billing and a loyalty discount.
        SubscriptionQuote quote = new SubscriptionQuote(customerId, planCode, seats, seatUnitPrice);
        quote.setCurrency(currency);
        quote.setBillingPeriod(BillingPeriods.YEARLY);
        quote.setTaxRegion(taxRegion);
        quote.setDiscountPercent(new BigDecimal("10"));
        quote.setTrialDays(0);
        quote.setSupportTier(SupportTiers.STANDARD);
        validator.validate(quote);
        return quote;
    }
}
