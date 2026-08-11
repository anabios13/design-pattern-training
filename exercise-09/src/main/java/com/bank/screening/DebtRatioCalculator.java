package com.bank.screening;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class DebtRatioCalculator {
    public BigDecimal calculateRatio(BigDecimal monthlyDebt, BigDecimal monthlyIncome, BigDecimal requestedAmount, ProductType productType) {
        if (monthlyIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return new BigDecimal("9.99");
        }
        BigDecimal installment = estimatedInstallment(requestedAmount, productType);
        BigDecimal totalDebt = monthlyDebt.add(installment);
        return totalDebt.divide(monthlyIncome, 4, RoundingMode.HALF_UP);
    }

    public boolean exceedsHardLimit(BigDecimal ratio, ProductType productType) {
        BigDecimal limit = switch (productType) {
            case MORTGAGE -> new BigDecimal("0.45");
            case PERSONAL_LOAN -> new BigDecimal("0.40");
            case CREDIT_CARD -> new BigDecimal("0.50");
        };
        return ratio.compareTo(limit) > 0;
    }

    public boolean inReviewBand(BigDecimal ratio, ProductType productType) {
        BigDecimal soft = switch (productType) {
            case MORTGAGE -> new BigDecimal("0.40");
            case PERSONAL_LOAN -> new BigDecimal("0.35");
            case CREDIT_CARD -> new BigDecimal("0.45");
        };
        BigDecimal hard = switch (productType) {
            case MORTGAGE -> new BigDecimal("0.45");
            case PERSONAL_LOAN -> new BigDecimal("0.40");
            case CREDIT_CARD -> new BigDecimal("0.50");
        };
        return ratio.compareTo(soft) > 0 && ratio.compareTo(hard) <= 0;
    }

    private BigDecimal estimatedInstallment(BigDecimal requestedAmount, ProductType productType) {
        // Упрощённая оценка платежа: доля от суммы в месяц.
        BigDecimal fraction = switch (productType) {
            case MORTGAGE -> new BigDecimal("0.005");
            case PERSONAL_LOAN -> new BigDecimal("0.030");
            case CREDIT_CARD -> new BigDecimal("0.050");
        };
        return requestedAmount.multiply(fraction).setScale(2, RoundingMode.HALF_UP);
    }
}
