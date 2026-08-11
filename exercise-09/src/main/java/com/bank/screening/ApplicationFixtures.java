package com.bank.screening;

import java.math.BigDecimal;

public final class ApplicationFixtures {
    private ApplicationFixtures() {
    }

    public static LoanApplication solidMortgage(String applicationId) {
        return new LoanApplication(
                applicationId,
                "APP-100",
                "Anna Kowalski",
                "NID-100",
                ProductType.MORTGAGE,
                new BigDecimal("200000.00"),
                new BigDecimal("4500.00"),
                new BigDecimal("400.00"),
                "EMP-ACME",
                36,
                "PL",
                true
        );
    }

    public static LoanApplication solidPersonal(String applicationId) {
        return new LoanApplication(
                applicationId,
                "APP-200",
                "Boris Novak",
                "NID-200",
                ProductType.PERSONAL_LOAN,
                new BigDecimal("8000.00"),
                new BigDecimal("2200.00"),
                new BigDecimal("150.00"),
                "EMP-BETA",
                18,
                "PL",
                true
        );
    }

    public static LoanApplication solidCard(String applicationId) {
        return new LoanApplication(
                applicationId,
                "APP-300",
                "Clara Meyer",
                "NID-300",
                ProductType.CREDIT_CARD,
                new BigDecimal("3000.00"),
                new BigDecimal("1600.00"),
                new BigDecimal("50.00"),
                null,
                0,
                "DE",
                true
        );
    }
}
