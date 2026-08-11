package com.commerce.regions;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class MoneyAmount {
    private final BigDecimal value;
    private final String currency;

    public MoneyAmount(BigDecimal value, String currency) {
        this.value = Objects.requireNonNull(value);
        this.currency = Objects.requireNonNull(currency);
    }

    public static MoneyAmount of(String value, String currency) {
        return new MoneyAmount(new BigDecimal(value), currency);
    }

    public BigDecimal getValue() {
        return value;
    }

    public String getCurrency() {
        return currency;
    }

    public MoneyAmount plus(MoneyAmount other) {
        requireSameCurrency(other);
        return new MoneyAmount(value.add(other.value), currency);
    }

    public MoneyAmount minus(MoneyAmount other) {
        requireSameCurrency(other);
        return new MoneyAmount(value.subtract(other.value), currency);
    }

    public MoneyAmount multiply(BigDecimal factor) {
        return new MoneyAmount(value.multiply(factor), currency);
    }

    public MoneyAmount withScale(int scale, RoundingMode mode) {
        return new MoneyAmount(value.setScale(scale, mode), currency);
    }

    private void requireSameCurrency(MoneyAmount other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MoneyAmount that)) {
            return false;
        }
        return value.compareTo(that.value) == 0 && currency.equals(that.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value.stripTrailingZeros(), currency);
    }

    @Override
    public String toString() {
        return value + " " + currency;
    }
}
