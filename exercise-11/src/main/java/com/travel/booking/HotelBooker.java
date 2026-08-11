package com.travel.booking;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class HotelBooker {
    private final InMemoryInventoryRepository inventory;
    private final Map<String, String> reservations = new HashMap<>();
    private FlightBooker flightBooker;
    private CustomerNotifier notifier;
    private PaymentHoldService paymentHoldService;

    public HotelBooker(InMemoryInventoryRepository inventory) {
        this.inventory = inventory;
    }

    public void wire(FlightBooker flightBooker, CustomerNotifier notifier, PaymentHoldService paymentHoldService) {
        this.flightBooker = flightBooker;
        this.notifier = notifier;
        this.paymentHoldService = paymentHoldService;
    }

    public String reserve(BookingRequest request, String bookingId) {
        if (!inventory.hotelAvailable(request.getHotelCode())) {
            throw new BookingPartFailedException("HOTEL_UNAVAILABLE");
        }
        String reservationId = "HTL-" + UUID.randomUUID();
        reservations.put(reservationId, request.getHotelCode());
        return reservationId;
    }

    public void cancel(String reservationId, String bookingId, String email, String holdId) {
        if (reservationId != null) {
            reservations.remove(reservationId);
        }
        if (paymentHoldService != null && holdId != null && paymentHoldService.hasActiveHold(holdId)) {
            paymentHoldService.releaseHold(holdId);
        }
        if (notifier != null) {
            notifier.notifyCancelled(bookingId, email);
        }
        if (flightBooker != null) {
            flightBooker.acknowledgeHotelCancel(bookingId);
        }
    }

    public boolean isActive(String reservationId) {
        return reservations.containsKey(reservationId);
    }
}
