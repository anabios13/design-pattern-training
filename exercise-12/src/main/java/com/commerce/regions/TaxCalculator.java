package com.commerce.regions;

import java.math.BigDecimal;

public interface TaxCalculator {
    MoneyAmount taxOn(MoneyAmount net);

    String taxLabel();

    BigDecimal rate();
}
