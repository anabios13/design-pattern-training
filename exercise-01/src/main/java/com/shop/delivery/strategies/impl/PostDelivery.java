package com.shop.delivery.strategies.impl;

import com.shop.delivery.DeliveryRequest;
import com.shop.delivery.strategies.PricingRules;
import com.shop.delivery.strategies.DeliveryStrategy;

import java.math.BigDecimal;

public class PostDelivery implements DeliveryStrategy {

    @Override
    public BigDecimal calculate(DeliveryRequest request) {
        BigDecimal price;
        price = PricingRules.POST_BASE
                .add(PricingRules.POST_PER_KG.multiply(request.getWeightKg()));
        if (request.getDistanceKm().compareTo(PricingRules.POST_DISTANCE_THRESHOLD_KM) > 0) {
            price = price.add(PricingRules.POST_LONG_DISTANCE_FEE);
        }
        return price;
    }
}
