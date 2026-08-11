package com.travel.booking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CustomerNotifier {
    private final List<String> messages = new ArrayList<>();
    private String lastCancelBookingId;

    public void notifyConfirmed(String bookingId, String email) {
        messages.add("CONFIRMED|" + bookingId + "|" + email);
    }

    public void notifyFailed(String bookingId, String email, String reason) {
        messages.add("FAILED|" + bookingId + "|" + email + "|" + reason);
    }

    public void notifyCancelled(String bookingId, String email) {
        if (bookingId.equals(lastCancelBookingId)) {
            return;
        }
        lastCancelBookingId = bookingId;
        messages.add("CANCELLED|" + bookingId + "|" + email);
    }

    public List<String> messages() {
        return Collections.unmodifiableList(messages);
    }

    public long countForBooking(String bookingId) {
        return messages.stream().filter(m -> m.contains("|" + bookingId + "|")).count();
    }

    public long cancelCountForBooking(String bookingId) {
        return messages.stream().filter(m -> m.startsWith("CANCELLED|" + bookingId + "|")).count();
    }
}
