package com.commerce.regions;

import java.math.RoundingMode;

public final class UsRoundingPolicy implements RoundingPolicy {
    @Override
    public MoneyAmount round(MoneyAmount amount) {
        return amount.withScale(2, RoundingMode.HALF_EVEN);
    }
}
