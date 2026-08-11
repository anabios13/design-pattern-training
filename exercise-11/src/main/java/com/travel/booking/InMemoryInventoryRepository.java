package com.travel.booking;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class InMemoryInventoryRepository {
    private final Set<String> availableHotels = new HashSet<>();
    private final Set<String> availableFlights = new HashSet<>();
    private final Set<String> availableTransfers = new HashSet<>();
    private final Map<String, Boolean> insuranceAllowedByRoute = new HashMap<>();
    private final Set<String> blockedHotels = new HashSet<>();
    private final Set<String> blockedFlights = new HashSet<>();

    public void addHotel(String hotelCode) {
        availableHotels.add(hotelCode);
    }

    public void addFlight(String flightCode) {
        availableFlights.add(flightCode);
    }

    public void addTransfer(String transferCode) {
        availableTransfers.add(transferCode);
    }

    public void allowInsurance(String routeKey, boolean allowed) {
        insuranceAllowedByRoute.put(routeKey, allowed);
    }

    public void blockHotel(String hotelCode) {
        blockedHotels.add(hotelCode);
    }

    public void blockFlight(String flightCode) {
        blockedFlights.add(flightCode);
    }

    public boolean hotelAvailable(String hotelCode) {
        return availableHotels.contains(hotelCode) && !blockedHotels.contains(hotelCode);
    }

    public boolean flightAvailable(String flightCode) {
        return availableFlights.contains(flightCode) && !blockedFlights.contains(flightCode);
    }

    public boolean transferAvailable(String transferCode) {
        return availableTransfers.contains(transferCode);
    }

    public boolean insuranceAllowed(String routeKey) {
        return insuranceAllowedByRoute.getOrDefault(routeKey, true);
    }
}
