package com.travel.booking;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryBookingRepository {
    private final Map<String, BookingRecord> byId = new HashMap<>();

    public void save(BookingRecord record) {
        byId.put(record.getBookingId(), record);
    }

    public Optional<BookingRecord> findById(String bookingId) {
        return Optional.ofNullable(byId.get(bookingId));
    }

    public Collection<BookingRecord> findAll() {
        return byId.values();
    }
}
