package com.saas.quotes;

import java.math.BigDecimal;
import java.util.List;

public class SalesDesk {

    private final QuoteValidator validator = new QuoteValidator();

    public SubscriptionQuote createQuote(
            String customerId,
            String planCode,
            int seats,
            BigDecimal seatUnitPrice,
            String currency,
            String taxRegion,
            List<QuoteLineItem> addons,
            BigDecimal discountPercent,
            int trialDays,
            String supportTier) {

        SubscriptionQuote quote = new SubscriptionQuote(
                customerId,
                planCode,
                seats,
                seatUnitPrice,
                currency,
                BillingPeriods.MONTHLY,
                taxRegion,
                discountPercent,
                trialDays,
                supportTier);
        quote.setAddons(addons);
        validator.validate(quote);
        return quote;
    }
}
