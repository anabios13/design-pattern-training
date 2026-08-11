package com.bank.screening;

import java.util.HashSet;
import java.util.Set;

public final class FraudBlacklist {
    private final Set<String> blockedNationalIds = new HashSet<>();
    private final Set<String> blockedApplicantIds = new HashSet<>();
    private final Set<String> watchlistApplicantIds = new HashSet<>();

    public void blockNationalId(String nationalId) {
        blockedNationalIds.add(nationalId);
    }

    public void blockApplicant(String applicantId) {
        blockedApplicantIds.add(applicantId);
    }

    public void watchApplicant(String applicantId) {
        watchlistApplicantIds.add(applicantId);
    }

    public boolean isBlocked(LoanApplication application) {
        return blockedNationalIds.contains(application.getNationalId())
                || blockedApplicantIds.contains(application.getApplicantId());
    }

    public boolean isOnWatchlist(LoanApplication application) {
        return watchlistApplicantIds.contains(application.getApplicantId());
    }
}
