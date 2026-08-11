package com.travel.booking;

import java.util.Objects;

public final class BookingRecord {
    private final String bookingId;
    private final String requestId;
    private final String customerId;
    private BookingStatus status;
    private String hotelReservationId;
    private String flightReservationId;
    private String transferReservationId;
    private String insurancePolicyId;
    private String paymentHoldId;
    private int loyaltyPointsAwarded;
    private String failureReason;

    public BookingRecord(String bookingId, String requestId, String customerId) {
        this.bookingId = Objects.requireNonNull(bookingId);
        this.requestId = Objects.requireNonNull(requestId);
        this.customerId = Objects.requireNonNull(customerId);
        this.status = BookingStatus.PENDING;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public String getHotelReservationId() {
        return hotelReservationId;
    }

    public void setHotelReservationId(String hotelReservationId) {
        this.hotelReservationId = hotelReservationId;
    }

    public String getFlightReservationId() {
        return flightReservationId;
    }

    public void setFlightReservationId(String flightReservationId) {
        this.flightReservationId = flightReservationId;
    }

    public String getTransferReservationId() {
        return transferReservationId;
    }

    public void setTransferReservationId(String transferReservationId) {
        this.transferReservationId = transferReservationId;
    }

    public String getInsurancePolicyId() {
        return insurancePolicyId;
    }

    public void setInsurancePolicyId(String insurancePolicyId) {
        this.insurancePolicyId = insurancePolicyId;
    }

    public String getPaymentHoldId() {
        return paymentHoldId;
    }

    public void setPaymentHoldId(String paymentHoldId) {
        this.paymentHoldId = paymentHoldId;
    }

    public int getLoyaltyPointsAwarded() {
        return loyaltyPointsAwarded;
    }

    public void setLoyaltyPointsAwarded(int loyaltyPointsAwarded) {
        this.loyaltyPointsAwarded = loyaltyPointsAwarded;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
}
