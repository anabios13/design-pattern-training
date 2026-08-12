package com.shop.delivery.strategies.impl;

import com.shop.delivery.DeliveryRequest;
import com.shop.delivery.strategies.PricingRules;
import com.shop.delivery.strategies.DeliveryStrategy;

import java.math.BigDecimal;

public class CourierDelivery implements DeliveryStrategy {

    @Override
    public BigDecimal calculate(DeliveryRequest request) {
        return PricingRules.COURIER_BASE
                .add(PricingRules.COURIER_PER_KM.multiply(request.getDistanceKm()))
                .add(PricingRules.COURIER_PER_KG.multiply(request.getWeightKg()));
    }
}
