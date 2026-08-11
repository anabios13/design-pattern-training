package com.finance.imports;

import java.math.BigDecimal;
import java.util.Objects;

public class StatementRow {

    private final String externalId;
    private final String bookingDate;
    private final BigDecimal amount;
    private final String currency;
    private final String description;

    public StatementRow(
            String externalId,
            String bookingDate,
            BigDecimal amount,
            String currency,
            String description) {
        this.externalId = externalId;
        this.bookingDate = bookingDate;
        this.amount = amount;
        this.currency = currency;
        this.description = description;
    }

    public String getExternalId() {
        return externalId;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getDescription() {
        return description;
    }

    public StatementRow withCurrency(String normalizedCurrency) {
        return new StatementRow(externalId, bookingDate, amount, normalizedCurrency, description);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StatementRow that)) {
            return false;
        }
        return Objects.equals(externalId, that.externalId)
                && Objects.equals(bookingDate, that.bookingDate)
                && Objects.equals(amount, that.amount)
                && Objects.equals(currency, that.currency)
                && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(externalId, bookingDate, amount, currency, description);
    }
}
