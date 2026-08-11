package com.bank.screening;

import java.math.BigDecimal;

public final class ProductPolicyCatalog {
    public BigDecimal maxAmount(ProductType productType) {
        return switch (productType) {
            case MORTGAGE -> new BigDecimal("500000.00");
            case PERSONAL_LOAN -> new BigDecimal("50000.00");
            case CREDIT_CARD -> new BigDecimal("15000.00");
        };
    }

    public boolean requiresEmploymentCheck(ProductType productType) {
        // Кредитные карты допускают заявки без полной проверки занятости.
        return productType != ProductType.CREDIT_CARD;
    }

    public boolean requiresSanctionsCheck(ProductType productType) {
        return true;
    }

    public boolean strictIdentityForProduct(ProductType productType) {
        return productType == ProductType.MORTGAGE;
    }

    public int minEmployerReputation(ProductType productType) {
        return switch (productType) {
            case MORTGAGE -> 70;
            case PERSONAL_LOAN -> 40;
            case CREDIT_CARD -> 0;
        };
    }
}
