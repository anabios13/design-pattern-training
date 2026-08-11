package com.travel.booking;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class TransferBooker {
    private final InMemoryInventoryRepository inventory;
    private final Map<String, String> reservations = new HashMap<>();
    private final Set<String> preparedBookingIds = new HashSet<>();
    private final Map<String, String> bookingToReservation = new HashMap<>();
    private CustomerNotifier notifier;
    private HotelBooker hotelBooker;

    public TransferBooker(InMemoryInventoryRepository inventory) {
        this.inventory = inventory;
    }

    public void wire(CustomerNotifier notifier, HotelBooker hotelBooker) {
        this.notifier = notifier;
        this.hotelBooker = hotelBooker;
    }

    public void prepareForFlight(String bookingId, String transferCode) {
        preparedBookingIds.add(bookingId + ":" + transferCode);
    }

    public String reserve(BookingRequest request, String bookingId) {
        if (!inventory.transferAvailable(request.getTransferCode())) {
            throw new BookingPartFailedException("TRANSFER_UNAVAILABLE");
        }
        if (!preparedBookingIds.contains(bookingId + ":" + request.getTransferCode())) {
            prepareForFlight(bookingId, request.getTransferCode());
        }
        String reservationId = "TRN-" + UUID.randomUUID();
        reservations.put(reservationId, request.getTransferCode());
        bookingToReservation.put(bookingId, reservationId);
        return reservationId;
    }

    public void cancel(String reservationId, String bookingId, String email) {
        if (reservationId != null) {
            reservations.remove(reservationId);
        }
        bookingToReservation.remove(bookingId);
        if (notifier != null) {
            notifier.notifyCancelled(bookingId, email);
        }
    }

    public void cancelForFlight(String bookingId) {
        String reservationId = bookingToReservation.remove(bookingId);
        if (reservationId != null) {
            reservations.remove(reservationId);
        }
    }

    public boolean isActive(String reservationId) {
        return reservations.containsKey(reservationId);
    }
}
