package com.bank.screening;

import java.util.HashSet;
import java.util.Set;

public final class SanctionsList {
    private final Set<String> sanctionedCountries = new HashSet<>();
    private final Set<String> elevatedRiskCountries = new HashSet<>();

    public void sanctionCountry(String countryCode) {
        sanctionedCountries.add(countryCode.toUpperCase());
    }

    public void markElevatedRisk(String countryCode) {
        elevatedRiskCountries.add(countryCode.toUpperCase());
    }

    public boolean isSanctioned(String countryCode) {
        return sanctionedCountries.contains(countryCode.toUpperCase());
    }

    public boolean isElevatedRisk(String countryCode) {
        return elevatedRiskCountries.contains(countryCode.toUpperCase());
    }
}
