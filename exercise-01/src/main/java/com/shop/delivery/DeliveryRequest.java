package com.shop.delivery;

import java.math.BigDecimal;
import java.util.Objects;

public final class DeliveryRequest {

    private final BigDecimal weightKg;
    private final BigDecimal distanceKm;
    private final String methodCode;
    private final boolean fragile;

    public DeliveryRequest(BigDecimal weightKg, BigDecimal distanceKm, String methodCode, boolean fragile) {
        this.weightKg = weightKg;
        this.distanceKm = distanceKm;
        this.methodCode = methodCode;
        this.fragile = fragile;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public BigDecimal getDistanceKm() {
        return distanceKm;
    }

    public String getMethodCode() {
        return methodCode;
    }

    public boolean isFragile() {
        return fragile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryRequest that)) {
            return false;
        }
        return fragile == that.fragile
                && Objects.equals(weightKg, that.weightKg)
                && Objects.equals(distanceKm, that.distanceKm)
                && Objects.equals(methodCode, that.methodCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(weightKg, distanceKm, methodCode, fragile);
    }
}
