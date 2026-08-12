package com.shop.delivery.strategies.impl;

import com.shop.delivery.DeliveryRequest;
import com.shop.delivery.InvalidDeliveryRequestException;
import com.shop.delivery.strategies.DeliveryStrategy;
import com.shop.delivery.strategies.PricingRules;

import java.math.BigDecimal;

public class SameDayStrategy implements DeliveryStrategy {
    @Override
    public BigDecimal calculate(DeliveryRequest request) {
        if (request.getDistanceKm().compareTo(PricingRules.SAME_DAY_MAX_DISTANCE_KM) > 0) {
            throw new InvalidDeliveryRequestException(
                    "SAME_DAY delivery is limited to " + PricingRules.SAME_DAY_MAX_DISTANCE_KM + " km");
        }
        return PricingRules.SAME_DAY_BASE
                .add(PricingRules.SAME_DAY_PER_KM.multiply(request.getDistanceKm()))
                .add(PricingRules.SAME_DAY_PER_KG.multiply(request.getWeightKg()));
    }
}
