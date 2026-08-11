package com.travel.booking;

import java.time.LocalDate;
import java.util.Objects;

public final class BookingRequest {
    private final String requestId;
    private final String customerId;
    private final String customerEmail;
    private final String hotelCode;
    private final String flightCode;
    private final String transferCode;
    private final boolean includeInsurance;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final Money hotelPrice;
    private final Money flightPrice;
    private final Money transferPrice;
    private final Money insurancePrice;

    public BookingRequest(
            String requestId,
            String customerId,
            String customerEmail,
            String hotelCode,
            String flightCode,
            String transferCode,
            boolean includeInsurance,
            LocalDate checkIn,
            LocalDate checkOut,
            Money hotelPrice,
            Money flightPrice,
            Money transferPrice,
            Money insurancePrice
    ) {
        this.requestId = Objects.requireNonNull(requestId);
        this.customerId = Objects.requireNonNull(customerId);
        this.customerEmail = Objects.requireNonNull(customerEmail);
        this.hotelCode = Objects.requireNonNull(hotelCode);
        this.flightCode = Objects.requireNonNull(flightCode);
        this.transferCode = Objects.requireNonNull(transferCode);
        this.includeInsurance = includeInsurance;
        this.checkIn = Objects.requireNonNull(checkIn);
        this.checkOut = Objects.requireNonNull(checkOut);
        this.hotelPrice = Objects.requireNonNull(hotelPrice);
        this.flightPrice = Objects.requireNonNull(flightPrice);
        this.transferPrice = Objects.requireNonNull(transferPrice);
        this.insurancePrice = Objects.requireNonNull(insurancePrice);
    }

    public String getRequestId() {
        return requestId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getHotelCode() {
        return hotelCode;
    }

    public String getFlightCode() {
        return flightCode;
    }

    public String getTransferCode() {
        return transferCode;
    }

    public boolean isIncludeInsurance() {
        return includeInsurance;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public Money getHotelPrice() {
        return hotelPrice;
    }

    public Money getFlightPrice() {
        return flightPrice;
    }

    public Money getTransferPrice() {
        return transferPrice;
    }

    public Money getInsurancePrice() {
        return insurancePrice;
    }

    public Money totalPrice() {
        Money total = hotelPrice.plus(flightPrice).plus(transferPrice);
        if (includeInsurance) {
            total = total.plus(insurancePrice);
        }
        return total;
    }
}
