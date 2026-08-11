package com.travel.booking;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public final class LoyaltyPointsAccrual {
    private final Map<String, Integer> pointsByCustomer = new HashMap<>();
    private CustomerNotifier notifier;
    private PaymentHoldService paymentHoldService;

    public void wire(CustomerNotifier notifier, PaymentHoldService paymentHoldService) {
        this.notifier = notifier;
        this.paymentHoldService = paymentHoldService;
    }

    public int accrueForCapturedPayment(String customerId, String bookingId, Money amount) {
        int points = amount.getAmount().divide(new BigDecimal("10.00"), 0, RoundingMode.DOWN).intValue();
        pointsByCustomer.merge(customerId, points, Integer::sum);
        return points;
    }

    public void clawback(String customerId, int points) {
        int current = pointsByCustomer.getOrDefault(customerId, 0);
        pointsByCustomer.put(customerId, Math.max(0, current - points));
    }

    public int balance(String customerId) {
        return pointsByCustomer.getOrDefault(customerId, 0);
    }

    public void notifyAndTouchPaymentOnCancel(String bookingId, String email, String holdId) {
        if (paymentHoldService != null && holdId != null) {
            paymentHoldService.releaseHold(holdId);
        }
        if (notifier != null) {
            notifier.notifyCancelled(bookingId, email);
        }
    }
}
