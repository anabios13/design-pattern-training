package com.bank.screening;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class IdentityBureauClient {
    private final Set<String> verifiedNationalIds = new HashSet<>();
    private final Map<String, String> nationalIdToName = new HashMap<>();
    private final Set<String> softMatchIds = new HashSet<>();

    public void registerVerified(String nationalId, String fullName) {
        verifiedNationalIds.add(nationalId);
        nationalIdToName.put(nationalId, fullName);
    }

    public void registerSoftMatch(String nationalId) {
        softMatchIds.add(nationalId);
    }

    public boolean isVerified(String nationalId) {
        return verifiedNationalIds.contains(nationalId);
    }

    public boolean nameMatches(String nationalId, String fullName) {
        String registered = nationalIdToName.get(nationalId);
        return registered != null && registered.equalsIgnoreCase(fullName.trim());
    }

    public boolean isSoftMatch(String nationalId) {
        return softMatchIds.contains(nationalId);
    }
}
