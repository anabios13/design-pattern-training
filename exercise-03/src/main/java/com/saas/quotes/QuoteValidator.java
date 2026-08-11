package com.saas.quotes;

import java.math.BigDecimal;

public class QuoteValidator {

    public void validate(SubscriptionQuote quote) {
        if (quote == null) {
            throw new QuoteValidationException("Quote is required");
        }
        if (quote.getCustomerId() == null || quote.getCustomerId().isBlank()) {
            throw new QuoteValidationException("Customer id is required");
        }
        if (quote.getPlanCode() == null || quote.getPlanCode().isBlank()) {
            throw new QuoteValidationException("Plan code is required");
        }
        if (quote.getSeats() <= 0) {
            throw new QuoteValidationException("At least one seat is required");
        }
        if (quote.getSeatUnitPrice() == null || quote.getSeatUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new QuoteValidationException("Seat unit price cannot be negative");
        }
        if (quote.getCurrency() == null || quote.getCurrency().isBlank()) {
            throw new QuoteValidationException("Currency is required");
        }
        if (quote.getBillingPeriod() == null || quote.getBillingPeriod().isBlank()) {
            throw new QuoteValidationException("Billing period is required");
        }
        if (quote.getDiscountPercent() != null
                && (quote.getDiscountPercent().compareTo(BigDecimal.ZERO) < 0
                || quote.getDiscountPercent().compareTo(new BigDecimal("100")) > 0)) {
            throw new QuoteValidationException("Discount percent must be between 0 and 100");
        }
        if (quote.getTrialDays() < 0) {
            throw new QuoteValidationException("Trial days cannot be negative");
        }
        if (quote.getTaxRegion() == null || quote.getTaxRegion().isBlank()) {
            throw new QuoteValidationException("Tax region is required");
        }
    }
}
