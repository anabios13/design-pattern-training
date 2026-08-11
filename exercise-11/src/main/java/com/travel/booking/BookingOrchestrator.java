package com.travel.booking;

import java.util.concurrent.atomic.AtomicLong;

public final class BookingOrchestrator {
    private final InMemoryBookingRepository bookingRepository;
    private final HotelBooker hotelBooker;
    private final FlightBooker flightBooker;
    private final TransferBooker transferBooker;
    private final InsuranceVendor insuranceVendor;
    private final PaymentHoldService paymentHoldService;
    private final LoyaltyPointsAccrual loyaltyPointsAccrual;
    private final CustomerNotifier customerNotifier;
    private final AtomicLong bookingSequence = new AtomicLong(1000);

    public BookingOrchestrator(
            InMemoryBookingRepository bookingRepository,
            HotelBooker hotelBooker,
            FlightBooker flightBooker,
            TransferBooker transferBooker,
            InsuranceVendor insuranceVendor,
            PaymentHoldService paymentHoldService,
            LoyaltyPointsAccrual loyaltyPointsAccrual,
            CustomerNotifier customerNotifier
    ) {
        this.bookingRepository = bookingRepository;
        this.hotelBooker = hotelBooker;
        this.flightBooker = flightBooker;
        this.transferBooker = transferBooker;
        this.insuranceVendor = insuranceVendor;
        this.paymentHoldService = paymentHoldService;
        this.loyaltyPointsAccrual = loyaltyPointsAccrual;
        this.customerNotifier = customerNotifier;
    }

    public BookingRecord book(BookingRequest request) {
        String bookingId = "BK-" + bookingSequence.getAndIncrement();
        BookingRecord record = new BookingRecord(bookingId, request.getRequestId(), request.getCustomerId());
        bookingRepository.save(record);

        String holdId = null;
        try {
            holdId = paymentHoldService.placeHold(bookingId, request.totalPrice());
            record.setPaymentHoldId(holdId);

            String hotelRes = hotelBooker.reserve(request, bookingId);
            record.setHotelReservationId(hotelRes);

            String flightRes = flightBooker.reserve(request, bookingId);
            record.setFlightReservationId(flightRes);

            String transferRes = transferBooker.reserve(request, bookingId);
            record.setTransferReservationId(transferRes);

            if (request.isIncludeInsurance()) {
                String policyId = insuranceVendor.issue(request, bookingId);
                record.setInsurancePolicyId(policyId);
            }

            paymentHoldService.captureAndNotifyLoyalty(
                    holdId,
                    request.getCustomerId(),
                    bookingId,
                    request.getCustomerEmail()
            );
            int awarded = request.totalPrice().getAmount()
                    .divide(java.math.BigDecimal.TEN, 0, java.math.RoundingMode.DOWN)
                    .intValue();
            record.setLoyaltyPointsAwarded(awarded);
            record.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(record);
            return record;
        } catch (BookingPartFailedException ex) {
            compensatePartial(record, request, holdId, ex.getMessage());
            record.setStatus(BookingStatus.FAILED);
            record.setFailureReason(ex.getMessage());
            bookingRepository.save(record);
            customerNotifier.notifyFailed(bookingId, request.getCustomerEmail(), ex.getMessage());
            return record;
        }
    }

    public BookingRecord cancel(String bookingId, String customerEmail) {
        BookingRecord record = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown booking " + bookingId));
        if (record.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed bookings can be cancelled");
        }

        if (record.getLoyaltyPointsAwarded() > 0) {
            loyaltyPointsAccrual.clawback(record.getCustomerId(), record.getLoyaltyPointsAwarded());
        }

        hotelBooker.cancel(record.getHotelReservationId(), bookingId, customerEmail, record.getPaymentHoldId());
        flightBooker.cancel(record.getFlightReservationId(), bookingId, customerEmail);
        transferBooker.cancel(record.getTransferReservationId(), bookingId, customerEmail);
        if (record.getInsurancePolicyId() != null) {
            insuranceVendor.cancel(record.getInsurancePolicyId(), bookingId, customerEmail);
        }
        loyaltyPointsAccrual.notifyAndTouchPaymentOnCancel(bookingId, customerEmail, record.getPaymentHoldId());

        record.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(record);
        return record;
    }

    private void compensatePartial(BookingRecord record, BookingRequest request, String holdId, String reason) {
        if (record.getInsurancePolicyId() != null) {
            insuranceVendor.cancel(record.getInsurancePolicyId(), record.getBookingId(), request.getCustomerEmail());
        }
        if (record.getTransferReservationId() != null) {
            transferBooker.cancel(record.getTransferReservationId(), record.getBookingId(), request.getCustomerEmail());
        }
        if (record.getFlightReservationId() != null) {
            flightBooker.cancel(record.getFlightReservationId(), record.getBookingId(), request.getCustomerEmail());
        }
        if (record.getHotelReservationId() != null) {
            hotelBooker.cancel(record.getHotelReservationId(), record.getBookingId(), request.getCustomerEmail(), holdId);
        }
        if (holdId != null && paymentHoldService.hasActiveHold(holdId)) {
            paymentHoldService.releaseHold(holdId);
        }
    }
}
