package com.saas.quotes;

import java.math.BigDecimal;
import java.util.List;

public class PartnerPortal {

    private final QuoteValidator validator = new QuoteValidator();

    public SubscriptionQuote createPartnerQuote(
            String customerId,
            String planCode,
            int seats,
            BigDecimal seatUnitPrice,
            String currency,
            String taxRegion,
            List<QuoteLineItem> partnerAddons) {

        SubscriptionQuote quote = new SubscriptionQuote(
                customerId,
                planCode,
                seats,
                seatUnitPrice,
                currency,
                BillingPeriods.MONTHLY,
                taxRegion);
        quote.setDiscountPercent(new BigDecimal("25"));
        quote.setTrialDays(14);
        quote.setSupportTier(SupportTiers.PREMIUM);
        quote.setAddons(partnerAddons);
        validator.validate(quote);
        return quote;
    }
}
