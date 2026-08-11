package com.travel.booking;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class FlightBooker {
    private final InMemoryInventoryRepository inventory;
    private final Map<String, String> reservations = new HashMap<>();
    private final Set<String> hotelCancelAcks = new HashSet<>();
    private TransferBooker transferBooker;
    private CustomerNotifier notifier;
    private InsuranceVendor insuranceVendor;

    public FlightBooker(InMemoryInventoryRepository inventory) {
        this.inventory = inventory;
    }

    public void wire(TransferBooker transferBooker, CustomerNotifier notifier, InsuranceVendor insuranceVendor) {
        this.transferBooker = transferBooker;
        this.notifier = notifier;
        this.insuranceVendor = insuranceVendor;
    }

    public String reserve(BookingRequest request, String bookingId) {
        if (!inventory.flightAvailable(request.getFlightCode())) {
            throw new BookingPartFailedException("FLIGHT_UNAVAILABLE");
        }
        String reservationId = "FLT-" + UUID.randomUUID();
        reservations.put(reservationId, request.getFlightCode());
        if (transferBooker != null) {
            transferBooker.prepareForFlight(bookingId, request.getTransferCode());
        }
        return reservationId;
    }

    public void cancel(String reservationId, String bookingId, String email) {
        if (reservationId != null) {
            reservations.remove(reservationId);
        }
        if (transferBooker != null) {
            transferBooker.cancelForFlight(bookingId);
        }
        if (insuranceVendor != null) {
            insuranceVendor.cancelLinkedToFlight(bookingId);
        }
        if (notifier != null) {
            notifier.notifyCancelled(bookingId, email);
        }
    }

    public void acknowledgeHotelCancel(String bookingId) {
        hotelCancelAcks.add(bookingId);
    }

    public boolean isActive(String reservationId) {
        return reservations.containsKey(reservationId);
    }

    public boolean acknowledgedHotelCancel(String bookingId) {
        return hotelCancelAcks.contains(bookingId);
    }
}
