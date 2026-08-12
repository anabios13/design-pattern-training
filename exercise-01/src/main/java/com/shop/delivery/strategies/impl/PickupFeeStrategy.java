package com.shop.delivery.strategies.impl;

import com.shop.delivery.DeliveryRequest;
import com.shop.delivery.strategies.DeliveryStrategy;
import com.shop.delivery.strategies.PricingRules;

import java.math.BigDecimal;

public class PickupFeeStrategy implements DeliveryStrategy {

    @Override
    public BigDecimal calculate(DeliveryRequest request) {
        return PricingRules.PICKUP_FEE;
    }
}
