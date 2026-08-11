package com.saas.quotes;

import java.math.BigDecimal;
import java.util.Objects;

public class QuoteLineItem {

    private final String sku;
    private final String description;
    private final int quantity;
    private final BigDecimal unitPrice;

    public QuoteLineItem(String sku, String description, int quantity, BigDecimal unitPrice) {
        this.sku = sku;
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getSku() {
        return sku;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof QuoteLineItem that)) {
            return false;
        }
        return quantity == that.quantity
                && Objects.equals(sku, that.sku)
                && Objects.equals(description, that.description)
                && Objects.equals(unitPrice, that.unitPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku, description, quantity, unitPrice);
    }
}
