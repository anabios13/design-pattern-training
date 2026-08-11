package com.travel.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TravelBookingTest {
    private TravelBookingApp app;

    @BeforeEach
    void setUp() {
        app = TravelBookingApp.create();
    }

    @Test
    void successfulFullBookingConfirmsAllParts() {
        BookingRequest request = sampleRequest(true);
        BookingRecord record = app.orchestrator().book(request);

        assertEquals(BookingStatus.CONFIRMED, record.getStatus());
        assertNotNull(record.getHotelReservationId());
        assertNotNull(record.getFlightReservationId());
        assertNotNull(record.getTransferReservationId());
        assertNotNull(record.getInsurancePolicyId());
        assertNotNull(record.getPaymentHoldId());
        assertTrue(app.hotelBooker().isActive(record.getHotelReservationId()));
        assertTrue(app.flightBooker().isActive(record.getFlightReservationId()));
        assertTrue(app.transferBooker().isActive(record.getTransferReservationId()));
        assertTrue(app.insuranceVendor().isActive(record.getInsurancePolicyId()));
        assertTrue(app.payments().hasActiveHold(record.getPaymentHoldId()));
        assertEquals(1, app.notifier().countForBooking(record.getBookingId()));
        assertTrue(app.notifier().messages().get(0).startsWith("CONFIRMED|"));
    }

    @Test
    void awardsLoyaltyPointsOnSuccessfulBooking() {
        BookingRequest request = sampleRequest(true);
        BookingRecord record = app.orchestrator().book(request);
        // total = 120+200+40+30 = 390 => 39 points
        assertEquals(39, record.getLoyaltyPointsAwarded());
        assertEquals(39, app.loyalty().balance(request.getCustomerId()));
    }

    @Test
    void partialFailureOnFlightRollsBackHotelAndReleasesHold() {
        BookingRequest request = sampleRequest(true);
        app.inventory().blockFlight("FL-100");

        BookingRecord record = app.orchestrator().book(request);

        assertEquals(BookingStatus.FAILED, record.getStatus());
        assertEquals("FLIGHT_UNAVAILABLE", record.getFailureReason());
        assertFalse(app.hotelBooker().isActive(record.getHotelReservationId()));
        assertTrue(app.payments().isReleased(record.getPaymentHoldId()));
        assertTrue(app.notifier().messages().stream().anyMatch(m -> m.startsWith("FAILED|")));
    }

    @Test
    void partialFailureOnInsuranceRollsBackPreviousParts() {
        BookingRequest request = new BookingRequest(
                "REQ-INS",
                "CUST-1",
                "a@example.com",
                "HOTEL-INN",
                "FL-100",
                "TR-CITY",
                true,
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 5),
                Money.of("100.00", "EUR"),
                Money.of("180.00", "EUR"),
                Money.of("35.00", "EUR"),
                Money.of("25.00", "EUR")
        );

        BookingRecord record = app.orchestrator().book(request);

        assertEquals(BookingStatus.FAILED, record.getStatus());
        assertEquals("INSURANCE_BLOCKED", record.getFailureReason());
        assertTrue(app.payments().isReleased(record.getPaymentHoldId()));
        assertFalse(app.hotelBooker().isActive(record.getHotelReservationId()));
        assertFalse(app.flightBooker().isActive(record.getFlightReservationId()));
        assertFalse(app.transferBooker().isActive(record.getTransferReservationId()));
    }

    @Test
    void cancelNotifiesOnceAndReleasesPaymentHold() {
        BookingRequest request = sampleRequest(true);
        BookingRecord record = app.orchestrator().book(request);
        String bookingId = record.getBookingId();
        String holdId = record.getPaymentHoldId();

        BookingRecord cancelled = app.orchestrator().cancel(bookingId, request.getCustomerEmail());

        assertEquals(BookingStatus.CANCELLED, cancelled.getStatus());
        assertEquals(1, app.notifier().cancelCountForBooking(bookingId));
        assertTrue(app.payments().isReleased(holdId));
        assertFalse(app.hotelBooker().isActive(record.getHotelReservationId()));
        assertFalse(app.flightBooker().isActive(record.getFlightReservationId()));
        assertFalse(app.transferBooker().isActive(record.getTransferReservationId()));
        assertFalse(app.insuranceVendor().isActive(record.getInsurancePolicyId()));
        assertEquals(0, app.loyalty().balance(request.getCustomerId()));
    }

    @Test
    void bookingWithoutInsuranceStillWorks() {
        BookingRequest request = sampleRequest(false);
        BookingRecord record = app.orchestrator().book(request);
        assertEquals(BookingStatus.CONFIRMED, record.getStatus());
        assertEquals(null, record.getInsurancePolicyId());
        assertEquals(36, record.getLoyaltyPointsAwarded());
    }

    private BookingRequest sampleRequest(boolean insurance) {
        return new BookingRequest(
                "REQ-1",
                "CUST-1",
                "traveler@example.com",
                "HOTEL-RITZ",
                "FL-100",
                "TR-AIRPORT",
                insurance,
                LocalDate.of(2026, 10, 10),
                LocalDate.of(2026, 10, 14),
                Money.of("120.00", "EUR"),
                Money.of("200.00", "EUR"),
                Money.of("40.00", "EUR"),
                Money.of("30.00", "EUR")
        );
    }
}
