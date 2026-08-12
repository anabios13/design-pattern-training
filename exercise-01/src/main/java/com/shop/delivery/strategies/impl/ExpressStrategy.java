package com.shop.delivery.strategies.impl;

import com.shop.delivery.DeliveryRequest;
import com.shop.delivery.strategies.DeliveryStrategy;
import com.shop.delivery.strategies.PricingRules;

import java.math.BigDecimal;

public class ExpressStrategy implements DeliveryStrategy {
    @Override
    public BigDecimal calculate(DeliveryRequest request) {
        return PricingRules.EXPRESS_BASE
                .add(PricingRules.EXPRESS_PER_KM.multiply(request.getDistanceKm()))
                .add(PricingRules.EXPRESS_PER_KG.multiply(request.getWeightKg()));
    }
}
