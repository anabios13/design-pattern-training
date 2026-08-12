package com.shop.delivery.strategies;

import com.shop.delivery.DeliveryRequest;

import java.math.BigDecimal;

public interface DeliveryStrategy {
    BigDecimal calculate(DeliveryRequest request);
}
