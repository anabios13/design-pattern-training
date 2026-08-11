package com.travel.booking;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class InsuranceVendor {
    private final InMemoryInventoryRepository inventory;
    private final Map<String, String> policies = new HashMap<>();
    private final Map<String, String> bookingToPolicy = new HashMap<>();
    private final Set<String> cancelledByFlight = new HashSet<>();
    private CustomerNotifier notifier;
    private LoyaltyPointsAccrual loyaltyPointsAccrual;

    public InsuranceVendor(InMemoryInventoryRepository inventory) {
        this.inventory = inventory;
    }

    public void wire(CustomerNotifier notifier, LoyaltyPointsAccrual loyaltyPointsAccrual) {
        this.notifier = notifier;
        this.loyaltyPointsAccrual = loyaltyPointsAccrual;
    }

    public String issue(BookingRequest request, String bookingId) {
        String routeKey = request.getFlightCode() + ">" + request.getHotelCode();
        if (!inventory.insuranceAllowed(routeKey)) {
            throw new BookingPartFailedException("INSURANCE_BLOCKED");
        }
        String policyId = "INS-" + UUID.randomUUID();
        policies.put(policyId, routeKey);
        bookingToPolicy.put(bookingId, policyId);
        return policyId;
    }

    public void cancel(String policyId, String bookingId, String email) {
        if (policyId != null) {
            policies.remove(policyId);
        }
        bookingToPolicy.remove(bookingId);
        if (notifier != null) {
            notifier.notifyCancelled(bookingId, email);
        }
    }

    public void cancelLinkedToFlight(String bookingId) {
        String policyId = bookingToPolicy.remove(bookingId);
        if (policyId != null) {
            policies.remove(policyId);
            cancelledByFlight.add(bookingId);
        }
    }

    public boolean isActive(String policyId) {
        return policies.containsKey(policyId);
    }

    public boolean cancelledViaFlight(String bookingId) {
        return cancelledByFlight.contains(bookingId);
    }
}
