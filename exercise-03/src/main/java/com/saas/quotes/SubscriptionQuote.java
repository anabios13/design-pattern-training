package com.saas.quotes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SubscriptionQuote {

    private String customerId;
    private String planCode;
    private int seats;
    private List<QuoteLineItem> addons = new ArrayList<>();
    private BigDecimal discountPercent = BigDecimal.ZERO;
    private String billingPeriod = BillingPeriods.MONTHLY;
    private String taxRegion;
    private int trialDays;
    private String supportTier = SupportTiers.BASIC;
    private String currency = "USD";
    private BigDecimal seatUnitPrice = BigDecimal.ZERO;

    public SubscriptionQuote(String customerId, String planCode, int seats, BigDecimal seatUnitPrice) {
        this.customerId = customerId;
        this.planCode = planCode;
        this.seats = seats;
        this.seatUnitPrice = seatUnitPrice;
    }

    public SubscriptionQuote(String customerId, String planCode, int seats, BigDecimal seatUnitPrice, String currency) {
        this(customerId, planCode, seats, seatUnitPrice);
        this.currency = currency;
    }

    public SubscriptionQuote(
            String customerId,
            String planCode,
            int seats,
            BigDecimal seatUnitPrice,
            String currency,
            String billingPeriod) {
        this(customerId, planCode, seats, seatUnitPrice, currency);
        this.billingPeriod = billingPeriod;
    }

    public SubscriptionQuote(
            String customerId,
            String planCode,
            int seats,
            BigDecimal seatUnitPrice,
            String currency,
            String billingPeriod,
            String taxRegion) {
        this(customerId, planCode, seats, seatUnitPrice, currency, billingPeriod);
        this.taxRegion = taxRegion;
    }

    public SubscriptionQuote(
            String customerId,
            String planCode,
            int seats,
            BigDecimal seatUnitPrice,
            String currency,
            String billingPeriod,
            String taxRegion,
            BigDecimal discountPercent) {
        this(customerId, planCode, seats, seatUnitPrice, currency, billingPeriod, taxRegion);
        this.discountPercent = discountPercent;
    }

    public SubscriptionQuote(
            String customerId,
            String planCode,
            int seats,
            BigDecimal seatUnitPrice,
            String currency,
            String billingPeriod,
            String taxRegion,
            BigDecimal discountPercent,
            int trialDays) {
        this(customerId, planCode, seats, seatUnitPrice, currency, billingPeriod, taxRegion, discountPercent);
        this.trialDays = trialDays;
    }

    public SubscriptionQuote(
            String customerId,
            String planCode,
            int seats,
            BigDecimal seatUnitPrice,
            String currency,
            String billingPeriod,
            String taxRegion,
            BigDecimal discountPercent,
            int trialDays,
            String supportTier) {
        this(customerId, planCode, seats, seatUnitPrice, currency, billingPeriod, taxRegion, discountPercent, trialDays);
        this.supportTier = supportTier;
    }

    public void setAddons(List<QuoteLineItem> addons) {
        this.addons = addons == null ? new ArrayList<>() : new ArrayList<>(addons);
    }

    public void addAddon(QuoteLineItem item) {
        this.addons.add(item);
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    public void setBillingPeriod(String billingPeriod) {
        this.billingPeriod = billingPeriod;
    }

    public void setTaxRegion(String taxRegion) {
        this.taxRegion = taxRegion;
    }

    public void setTrialDays(int trialDays) {
        this.trialDays = trialDays;
    }

    public void setSupportTier(String supportTier) {
        this.supportTier = supportTier;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getPlanCode() {
        return planCode;
    }

    public int getSeats() {
        return seats;
    }

    public List<QuoteLineItem> getAddons() {
        return Collections.unmodifiableList(addons);
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public String getBillingPeriod() {
        return billingPeriod;
    }

    public String getTaxRegion() {
        return taxRegion;
    }

    public int getTrialDays() {
        return trialDays;
    }

    public String getSupportTier() {
        return supportTier;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getSeatUnitPrice() {
        return seatUnitPrice;
    }

    public BigDecimal seatsSubtotal() {
        return seatUnitPrice.multiply(BigDecimal.valueOf(seats));
    }

    public BigDecimal addonsSubtotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (QuoteLineItem item : addons) {
            sum = sum.add(item.lineTotal());
        }
        return sum;
    }

    // Yearly billing is charged as 10 months upfront.
    public BigDecimal periodMultiplier() {
        if (BillingPeriods.YEARLY.equalsIgnoreCase(billingPeriod)) {
            return new BigDecimal("10");
        }
        return BigDecimal.ONE;
    }

    public BigDecimal supportFee() {
        if (SupportTiers.PREMIUM.equalsIgnoreCase(supportTier)) {
            return new BigDecimal("200.00");
        }
        if (SupportTiers.STANDARD.equalsIgnoreCase(supportTier)) {
            return new BigDecimal("50.00");
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal taxRate() {
        if (taxRegion == null) {
            return BigDecimal.ZERO;
        }
        return switch (taxRegion.toUpperCase()) {
            case "EU" -> new BigDecimal("0.20");
            case "US" -> new BigDecimal("0.08");
            case "UK" -> new BigDecimal("0.20");
            default -> BigDecimal.ZERO;
        };
    }

    public BigDecimal calculateTotal() {
        BigDecimal subtotal = seatsSubtotal()
                .add(addonsSubtotal())
                .add(supportFee())
                .multiply(periodMultiplier());

        BigDecimal discount = subtotal
                .multiply(discountPercent == null ? BigDecimal.ZERO : discountPercent)
                .divide(new BigDecimal("100"), 8, RoundingMode.HALF_UP);

        BigDecimal afterDiscount = subtotal.subtract(discount);
        BigDecimal tax = afterDiscount.multiply(taxRate());
        return afterDiscount.add(tax).setScale(2, RoundingMode.HALF_UP);
    }
}
