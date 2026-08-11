package com.shop.delivery;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DeliveryPriceService {

    public BigDecimal calculate(DeliveryRequest request) {
        validate(request);

        String method = request.getMethodCode().trim().toUpperCase();
        BigDecimal price;

        if (DeliveryMethodCodes.COURIER.equals(method)) {
            price = PricingRules.COURIER_BASE
                    .add(PricingRules.COURIER_PER_KM.multiply(request.getDistanceKm()))
                    .add(PricingRules.COURIER_PER_KG.multiply(request.getWeightKg()));
        } else if (DeliveryMethodCodes.POST.equals(method)) {
            price = PricingRules.POST_BASE
                    .add(PricingRules.POST_PER_KG.multiply(request.getWeightKg()));
            if (request.getDistanceKm().compareTo(PricingRules.POST_DISTANCE_THRESHOLD_KM) > 0) {
                price = price.add(PricingRules.POST_LONG_DISTANCE_FEE);
            }
        } else if (DeliveryMethodCodes.PICKUP.equals(method)) {
            price = PricingRules.PICKUP_FEE;
        } else if (DeliveryMethodCodes.EXPRESS.equals(method)) {
            price = PricingRules.EXPRESS_BASE
                    .add(PricingRules.EXPRESS_PER_KM.multiply(request.getDistanceKm()))
                    .add(PricingRules.EXPRESS_PER_KG.multiply(request.getWeightKg()));
        } else if (DeliveryMethodCodes.SAME_DAY.equals(method)) {
            // Same-day delivery is available only within a limited city radius.
            if (request.getDistanceKm().compareTo(PricingRules.SAME_DAY_MAX_DISTANCE_KM) > 0) {
                throw new InvalidDeliveryRequestException(
                        "SAME_DAY delivery is limited to " + PricingRules.SAME_DAY_MAX_DISTANCE_KM + " km");
            }
            price = PricingRules.SAME_DAY_BASE
                    .add(PricingRules.SAME_DAY_PER_KM.multiply(request.getDistanceKm()))
                    .add(PricingRules.SAME_DAY_PER_KG.multiply(request.getWeightKg()));
        } else {
            throw new InvalidDeliveryRequestException("Unknown delivery method: " + request.getMethodCode());
        }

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
