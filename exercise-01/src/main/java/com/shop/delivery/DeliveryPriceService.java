package com.shop.delivery;

import com.shop.delivery.factory.DeliveryMethodCodes;
import com.shop.delivery.factory.DeliveryTypeFactory;
import com.shop.delivery.strategies.DeliveryStrategy;
import com.shop.delivery.strategies.PricingRules;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DeliveryPriceService {

    public BigDecimal calculate(DeliveryRequest request) {
        validate(request);

        String method = request.getMethodCode().trim().toUpperCase();
        BigDecimal price;
        DeliveryStrategy deliveryStrategy;

        deliveryStrategy = DeliveryTypeFactory.getDeliveryStrategy(method);
        price = deliveryStrategy.calculate(request);
        price = price.setScale(2, RoundingMode.HALF_UP);
        return FragileSurcharge.apply(price, request.isFragile());
    }

    private void validate(DeliveryRequest request) {
        if (request == null) {
            throw new InvalidDeliveryRequestException("Delivery request is required");
        }
        if (request.getMethodCode() == null || request.getMethodCode().isBlank()) {
            throw new InvalidDeliveryRequestException("Delivery method is required");
        }
        if (request.getWeightKg() == null || request.getWeightKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidDeliveryRequestException("Weight must be greater than zero");
        }
        if (request.getDistanceKm() == null || request.getDistanceKm().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidDeliveryRequestException("Distance cannot be negative");
        }
    }
}
