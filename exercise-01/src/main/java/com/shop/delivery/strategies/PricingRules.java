package com.shop.delivery.strategies;

import java.math.BigDecimal;

public final class PricingRules {

    public static final BigDecimal COURIER_BASE = new BigDecimal("120.00");
    public static final BigDecimal COURIER_PER_KM = new BigDecimal("8.50");
    public static final BigDecimal COURIER_PER_KG = new BigDecimal("12.00");

    public static final BigDecimal POST_BASE = new BigDecimal("60.00");
    public static final BigDecimal POST_PER_KG = new BigDecimal("9.00");
    public static final BigDecimal POST_DISTANCE_THRESHOLD_KM = new BigDecimal("50");
    public static final BigDecimal POST_LONG_DISTANCE_FEE = new BigDecimal("40.00");

    public static final BigDecimal PICKUP_FEE = new BigDecimal("0.00");

    public static final BigDecimal EXPRESS_BASE = new BigDecimal("250.00");
    public static final BigDecimal EXPRESS_PER_KM = new BigDecimal("15.00");
    public static final BigDecimal EXPRESS_PER_KG = new BigDecimal("18.00");

    public static final BigDecimal SAME_DAY_BASE = new BigDecimal("400.00");
    public static final BigDecimal SAME_DAY_PER_KM = new BigDecimal("22.00");
    public static final BigDecimal SAME_DAY_PER_KG = new BigDecimal("25.00");
    public static final BigDecimal SAME_DAY_MAX_DISTANCE_KM = new BigDecimal("30");

    public static final BigDecimal FRAGILE_SURCHARGE_RATE = new BigDecimal("0.15");

    private PricingRules() {
    }
}
