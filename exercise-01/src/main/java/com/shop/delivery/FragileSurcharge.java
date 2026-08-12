package com.shop.delivery;

import com.shop.delivery.strategies.PricingRules;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class FragileSurcharge {

    private FragileSurcharge() {
    }

    // Fragile parcels require extra packaging and handling insurance.
    public static BigDecimal apply(BigDecimal basePrice, boolean fragile) {
        if (!fragile) {
            return basePrice;
        }
        BigDecimal surcharge = basePrice.multiply(PricingRules.FRAGILE_SURCHARGE_RATE);
        return basePrice.add(surcharge).setScale(2, RoundingMode.HALF_UP);
    }
}
