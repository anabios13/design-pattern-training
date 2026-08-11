package com.travel.booking;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PaymentHoldService {
    private final Map<String, Money> holds = new HashMap<>();
    private final Map<String, Boolean> released = new HashMap<>();
    private CustomerNotifier notifier;
    private LoyaltyPointsAccrual loyaltyPointsAccrual;

    public void wire(CustomerNotifier notifier, LoyaltyPointsAccrual loyaltyPointsAccrual) {
        this.notifier = notifier;
        this.loyaltyPointsAccrual = loyaltyPointsAccrual;
    }

    public String placeHold(String bookingId, Money amount) {
        String holdId = "HOLD-" + UUID.randomUUID();
        holds.put(holdId, amount);
        released.put(holdId, false);
        return holdId;
    }

    public void releaseHold(String holdId) {
        if (holdId == null) {
            return;
        }
        if (!holds.containsKey(holdId)) {
            throw new IllegalArgumentException("Unknown hold " + holdId);
        }
        released.put(holdId, true);
    }

    public void captureAndNotifyLoyalty(String holdId, String customerId, String bookingId, String email) {
        if (Boolean.TRUE.equals(released.get(holdId))) {
            throw new IllegalStateException("Hold already released");
        }
        if (loyaltyPointsAccrual != null) {
            loyaltyPointsAccrual.accrueForCapturedPayment(customerId, bookingId, holds.get(holdId));
        }
        if (notifier != null) {
            notifier.notifyConfirmed(bookingId, email);
        }
    }

    public boolean isReleased(String holdId) {
        return Boolean.TRUE.equals(released.get(holdId));
    }

    public boolean hasActiveHold(String holdId) {
        return holds.containsKey(holdId) && !isReleased(holdId);
    }

    public Money amountOf(String holdId) {
        return holds.get(holdId);
    }
}
