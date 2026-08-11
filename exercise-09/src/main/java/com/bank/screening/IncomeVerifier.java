package com.bank.screening;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public final class IncomeVerifier {
    private final Map<String, BigDecimal> bureauIncomeByApplicant = new HashMap<>();

    public void putBureauIncome(String applicantId, BigDecimal monthlyIncome) {
        bureauIncomeByApplicant.put(applicantId, monthlyIncome);
    }

    public BigDecimal resolveVerifiedIncome(LoanApplication application) {
        BigDecimal bureau = bureauIncomeByApplicant.get(application.getApplicantId());
        if (bureau == null) {
            return application.getDeclaredMonthlyIncome();
        }
        // Банк берёт минимум из заявленного и бюро, чтобы не завышать платёжеспособность.
        return bureau.min(application.getDeclaredMonthlyIncome()).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean meetsMinimum(BigDecimal verifiedIncome, ProductType productType) {
        BigDecimal minimum = switch (productType) {
            case MORTGAGE -> new BigDecimal("2500.00");
            case PERSONAL_LOAN -> new BigDecimal("1200.00");
            case CREDIT_CARD -> new BigDecimal("800.00");
        };
        return verifiedIncome.compareTo(minimum) >= 0;
    }

    public boolean isBorderline(BigDecimal verifiedIncome, ProductType productType) {
        BigDecimal minimum = switch (productType) {
            case MORTGAGE -> new BigDecimal("2500.00");
            case PERSONAL_LOAN -> new BigDecimal("1200.00");
            case CREDIT_CARD -> new BigDecimal("800.00");
        };
        BigDecimal upper = minimum.multiply(new BigDecimal("1.10"));
        return verifiedIncome.compareTo(minimum) >= 0 && verifiedIncome.compareTo(upper) < 0;
    }
}
