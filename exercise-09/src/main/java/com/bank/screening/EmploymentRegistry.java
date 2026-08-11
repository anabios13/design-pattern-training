package com.bank.screening;

import java.util.HashMap;
import java.util.Map;

public final class EmploymentRegistry {
    private final Map<String, EmployerRecord> employers = new HashMap<>();

    public void registerEmployer(String employerCode, String name, boolean active, int reputationScore) {
        employers.put(employerCode, new EmployerRecord(name, active, reputationScore));
    }

    public boolean isKnownEmployer(String employerCode) {
        return employerCode != null && employers.containsKey(employerCode);
    }

    public boolean isActiveEmployer(String employerCode) {
        EmployerRecord record = employers.get(employerCode);
        return record != null && record.active;
    }

    public int reputationScore(String employerCode) {
        EmployerRecord record = employers.get(employerCode);
        return record == null ? 0 : record.reputationScore;
    }

    public boolean meetsStability(LoanApplication application, ProductType productType) {
        int requiredMonths = switch (productType) {
            case MORTGAGE -> 24;
            case PERSONAL_LOAN -> 12;
            case CREDIT_CARD -> 3;
        };
        return application.getMonthsEmployed() >= requiredMonths;
    }

    private static final class EmployerRecord {
        private final String name;
        private final boolean active;
        private final int reputationScore;

        private EmployerRecord(String name, boolean active, int reputationScore) {
            this.name = name;
            this.active = active;
            this.reputationScore = reputationScore;
        }
    }
}
