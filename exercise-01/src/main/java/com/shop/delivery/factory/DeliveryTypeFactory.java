package com.shop.delivery.factory;

import com.shop.delivery.InvalidDeliveryRequestException;
import com.shop.delivery.strategies.DeliveryStrategy;
import com.shop.delivery.strategies.impl.*;

public class DeliveryTypeFactory {
    private DeliveryTypeFactory() {
    }

    public static DeliveryStrategy getDeliveryStrategy(String method) {
        if (DeliveryMethodCodes.COURIER.equals(method))
            return new CourierDelivery();
        else if (DeliveryMethodCodes.EXPRESS.equals(method))
            return new ExpressStrategy();
        else if (DeliveryMethodCodes.PICKUP.equals(method))
            return new PickupFeeStrategy();
        else if (DeliveryMethodCodes.POST.equals(method))
            return new PostDelivery();
        else if (DeliveryMethodCodes.SAME_DAY.equals(method))
            return new SameDayStrategy();
        else
            throw new InvalidDeliveryRequestException("Unknown delivery method: " + method);
    }
}
