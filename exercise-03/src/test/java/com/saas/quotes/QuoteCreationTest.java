package com.saas.quotes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuoteCreationTest {

    private SalesDesk salesDesk;
    private RenewalBot renewalBot;
    private PartnerPortal partnerPortal;
    private QuoteValidator validator;

    @BeforeEach
    void setUp() {
        salesDesk = new SalesDesk();
        renewalBot = new RenewalBot();
        partnerPortal = new PartnerPortal();
        validator = new QuoteValidator();
    }

    @Test
    void salesDeskCreatesMonthlyQuoteWithAddonsAndDiscount() {
        SubscriptionQuote quote = salesDesk.createQuote(
                "cust-1",
                "PRO",
                5,
                new BigDecimal("100.00"),
                "USD",
                "EU",
                List.of(new QuoteLineItem("ADD-SSO", "SSO addon", 2, new BigDecimal("30.00"))),
                new BigDecimal("5"),
                7,
                SupportTiers.PREMIUM);

        assertEquals("cust-1", quote.getCustomerId());
        assertEquals("PRO", quote.getPlanCode());
        assertEquals(5, quote.getSeats());
        assertEquals(BillingPeriods.MONTHLY, quote.getBillingPeriod());
        assertEquals(7, quote.getTrialDays());
        assertEquals(SupportTiers.PREMIUM, quote.getSupportTier());
        assertEquals(1, quote.getAddons().size());
        // seats 500 + addons 60 + support 200 = 760; -5% = 722; +20% tax = 866.40
        assertEquals(new BigDecimal("866.40"), quote.calculateTotal());
    }

    @Test
    void renewalBotCreatesYearlyQuoteWithLoyaltyDiscount() {
        SubscriptionQuote quote = renewalBot.createRenewalQuote(
                "cust-2",
                "TEAM",
                10,
                new BigDecimal("50.00"),
                "USD",
                "US");

        assertEquals(BillingPeriods.YEARLY, quote.getBillingPeriod());
        assertEquals(new BigDecimal("10"), quote.getDiscountPercent());
        assertEquals(0, quote.getTrialDays());
        assertEquals(SupportTiers.STANDARD, quote.getSupportTier());
        assertEquals(0, quote.getAddons().size());
        // (500 + 50) * 10 = 5500; -10% = 4950; +8% tax = 5346.00
        assertEquals(new BigDecimal("5346.00"), quote.calculateTotal());
    }

    @Test
    void partnerPortalCreatesQuoteWithPartnerTerms() {
        SubscriptionQuote quote = partnerPortal.createPartnerQuote(
                "cust-3",
                "GROWTH",
                3,
                new BigDecimal("80.00"),
                "GBP",
                "UK",
                List.of(new QuoteLineItem("ADD-API", "API pack", 1, new BigDecimal("100.00"))));

        assertEquals("GBP", quote.getCurrency());
        assertEquals(new BigDecimal("25"), quote.getDiscountPercent());
        assertEquals(14, quote.getTrialDays());
        assertEquals(SupportTiers.PREMIUM, quote.getSupportTier());
        // seats 240 + addon 100 + support 200 = 540; -25% = 405; +20% tax = 486.00
        assertEquals(new BigDecimal("486.00"), quote.calculateTotal());
    }

    @Test
    void validatorRequiresTaxRegion() {
        SubscriptionQuote quote = new SubscriptionQuote(
                "cust-x",
                "PRO",
                1,
                new BigDecimal("10.00"),
                "USD");

        assertThrows(QuoteValidationException.class, () -> validator.validate(quote));
    }

    @Test
    void validatorRejectsZeroSeats() {
        SubscriptionQuote quote = new SubscriptionQuote(
                "cust-x",
                "PRO",
                0,
                new BigDecimal("10.00"),
                "USD",
                BillingPeriods.MONTHLY,
                "EU");

        assertThrows(QuoteValidationException.class, () -> validator.validate(quote));
    }

    @Test
    void validatorRejectsDiscountAboveOneHundred() {
        SubscriptionQuote quote = new SubscriptionQuote(
                "cust-x",
                "PRO",
                2,
                new BigDecimal("10.00"),
                "USD",
                BillingPeriods.MONTHLY,
                "EU",
                new BigDecimal("120"));

        assertThrows(QuoteValidationException.class, () -> validator.validate(quote));
    }

    @Test
    void salesDeskRejectsMissingCustomer() {
        assertThrows(QuoteValidationException.class, () -> salesDesk.createQuote(
                " ",
                "PRO",
                1,
                new BigDecimal("10.00"),
                "USD",
                "EU",
                List.of(),
                BigDecimal.ZERO,
                0,
                SupportTiers.BASIC));
    }
}
