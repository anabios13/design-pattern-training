package com.travel.booking;

public final class TravelBookingApp {
    private final BookingOrchestrator orchestrator;
    private final CustomerNotifier notifier;
    private final PaymentHoldService paymentHoldService;
    private final LoyaltyPointsAccrual loyaltyPointsAccrual;
    private final InMemoryInventoryRepository inventory;
    private final HotelBooker hotelBooker;
    private final FlightBooker flightBooker;
    private final TransferBooker transferBooker;
    private final InsuranceVendor insuranceVendor;
    private final InMemoryBookingRepository bookingRepository;

    private TravelBookingApp(
            BookingOrchestrator orchestrator,
            CustomerNotifier notifier,
            PaymentHoldService paymentHoldService,
            LoyaltyPointsAccrual loyaltyPointsAccrual,
            InMemoryInventoryRepository inventory,
            HotelBooker hotelBooker,
            FlightBooker flightBooker,
            TransferBooker transferBooker,
            InsuranceVendor insuranceVendor,
            InMemoryBookingRepository bookingRepository
    ) {
        this.orchestrator = orchestrator;
        this.notifier = notifier;
        this.paymentHoldService = paymentHoldService;
        this.loyaltyPointsAccrual = loyaltyPointsAccrual;
        this.inventory = inventory;
        this.hotelBooker = hotelBooker;
        this.flightBooker = flightBooker;
        this.transferBooker = transferBooker;
        this.insuranceVendor = insuranceVendor;
        this.bookingRepository = bookingRepository;
    }

    public static TravelBookingApp create() {
        InMemoryInventoryRepository inventory = new InMemoryInventoryRepository();
        InMemoryBookingRepository bookings = new InMemoryBookingRepository();
        CustomerNotifier notifier = new CustomerNotifier();
        PaymentHoldService payments = new PaymentHoldService();
        LoyaltyPointsAccrual loyalty = new LoyaltyPointsAccrual();
        HotelBooker hotel = new HotelBooker(inventory);
        FlightBooker flight = new FlightBooker(inventory);
        TransferBooker transfer = new TransferBooker(inventory);
        InsuranceVendor insurance = new InsuranceVendor(inventory);

        payments.wire(notifier, loyalty);
        loyalty.wire(notifier, payments);
        hotel.wire(flight, notifier, payments);
        flight.wire(transfer, notifier, insurance);
        transfer.wire(notifier, hotel);
        insurance.wire(notifier, loyalty);

        BookingOrchestrator orchestrator = new BookingOrchestrator(
                bookings,
                hotel,
                flight,
                transfer,
                insurance,
                payments,
                loyalty,
                notifier
        );

        TravelBookingApp app = new TravelBookingApp(
                orchestrator, notifier, payments, loyalty, inventory,
                hotel, flight, transfer, insurance, bookings
        );
        app.seedInventory();
        return app;
    }

    private void seedInventory() {
        inventory.addHotel("HOTEL-RITZ");
        inventory.addHotel("HOTEL-INN");
        inventory.addFlight("FL-100");
        inventory.addFlight("FL-200");
        inventory.addTransfer("TR-CITY");
        inventory.addTransfer("TR-AIRPORT");
        inventory.allowInsurance("FL-100>HOTEL-RITZ", true);
        inventory.allowInsurance("FL-200>HOTEL-INN", true);
        inventory.allowInsurance("FL-100>HOTEL-INN", false);
    }

    public BookingOrchestrator orchestrator() {
        return orchestrator;
    }

    public CustomerNotifier notifier() {
        return notifier;
    }

    public PaymentHoldService payments() {
        return paymentHoldService;
    }

    public LoyaltyPointsAccrual loyalty() {
        return loyaltyPointsAccrual;
    }

    public InMemoryInventoryRepository inventory() {
        return inventory;
    }

    public HotelBooker hotelBooker() {
        return hotelBooker;
    }

    public FlightBooker flightBooker() {
        return flightBooker;
    }

    public TransferBooker transferBooker() {
        return transferBooker;
    }

    public InsuranceVendor insuranceVendor() {
        return insuranceVendor;
    }

    public InMemoryBookingRepository bookings() {
        return bookingRepository;
    }

    public static void main(String[] args) {
        TravelBookingApp app = create();
        System.out.println("travel booking ready, hotels seeded");
    }
}
