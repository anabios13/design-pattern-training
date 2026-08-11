package com.commerce.regions;

public interface RoundingPolicy {
    MoneyAmount round(MoneyAmount amount);
}
