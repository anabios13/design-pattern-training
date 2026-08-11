package com.commerce.regions;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class BrTaxCalculator implements TaxCalculator {
    private static final BigDecimal RATE = new BigDecimal("0.17");

    @Override
    public MoneyAmount taxOn(MoneyAmount net) {
        return net.multiply(RATE).withScale(4, RoundingMode.HALF_UP);
    }

    @Override
    public String taxLabel() {
        return "ICMS";
    }

    @Override
    public BigDecimal rate() {
        return RATE;
    }
}
