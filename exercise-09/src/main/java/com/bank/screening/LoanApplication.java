package com.bank.screening;

import java.math.BigDecimal;
import java.util.Objects;

public final class LoanApplication {
    private final String applicationId;
    private final String applicantId;
    private final String fullName;
    private final String nationalId;
    private final ProductType productType;
    private final BigDecimal requestedAmount;
    private final BigDecimal declaredMonthlyIncome;
    private final BigDecimal existingMonthlyDebt;
    private final String employerCode;
    private final int monthsEmployed;
    private final String countryCode;
    private final boolean identityDocumentsPresent;

    public LoanApplication(
            String applicationId,
            String applicantId,
            String fullName,
            String nationalId,
            ProductType productType,
            BigDecimal requestedAmount,
            BigDecimal declaredMonthlyIncome,
            BigDecimal existingMonthlyDebt,
            String employerCode,
            int monthsEmployed,
            String countryCode,
            boolean identityDocumentsPresent
    ) {
        this.applicationId = Objects.requireNonNull(applicationId);
        this.applicantId = Objects.requireNonNull(applicantId);
        this.fullName = Objects.requireNonNull(fullName);
        this.nationalId = Objects.requireNonNull(nationalId);
        this.productType = Objects.requireNonNull(productType);
        this.requestedAmount = Objects.requireNonNull(requestedAmount);
        this.declaredMonthlyIncome = Objects.requireNonNull(declaredMonthlyIncome);
        this.existingMonthlyDebt = Objects.requireNonNull(existingMonthlyDebt);
        this.employerCode = employerCode;
        this.monthsEmployed = monthsEmployed;
        this.countryCode = Objects.requireNonNull(countryCode);
        this.identityDocumentsPresent = identityDocumentsPresent;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public String getApplicantId() {
        return applicantId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public ProductType getProductType() {
        return productType;
    }

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public BigDecimal getDeclaredMonthlyIncome() {
        return declaredMonthlyIncome;
    }

    public BigDecimal getExistingMonthlyDebt() {
        return existingMonthlyDebt;
    }

    public String getEmployerCode() {
        return employerCode;
    }

    public int getMonthsEmployed() {
        return monthsEmployed;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public boolean isIdentityDocumentsPresent() {
        return identityDocumentsPresent;
    }
}
