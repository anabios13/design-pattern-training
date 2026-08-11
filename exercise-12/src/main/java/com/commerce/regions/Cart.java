package com.commerce.regions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Cart {
    private final String cartId;
    private final String regionCode;
    private final String currency;
    private final List<CartLine> lines = new ArrayList<>();

    public Cart(String cartId, String regionCode, String currency) {
        this.cartId = Objects.requireNonNull(cartId);
        this.regionCode = Objects.requireNonNull(regionCode);
        this.currency = Objects.requireNonNull(currency);
    }

    public void addLine(String sku, String description, MoneyAmount unitPrice, int quantity) {
        if (!unitPrice.getCurrency().equals(currency)) {
            throw new IllegalArgumentException("Line currency must match cart");
        }
        lines.add(new CartLine(sku, description, unitPrice, quantity));
    }

    public String getCartId() {
        return cartId;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public String getCurrency() {
        return currency;
    }

    public List<CartLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public MoneyAmount merchandiseTotal() {
        MoneyAmount total = MoneyAmount.of("0.00", currency);
        for (CartLine line : lines) {
            total = total.plus(line.lineTotal());
        }
        return total;
    }

    public static final class CartLine {
        private final String sku;
        private final String description;
        private final MoneyAmount unitPrice;
        private final int quantity;

        public CartLine(String sku, String description, MoneyAmount unitPrice, int quantity) {
            this.sku = sku;
            this.description = description;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }

        public String getSku() {
            return sku;
        }

        public String getDescription() {
            return description;
        }

        public MoneyAmount getUnitPrice() {
            return unitPrice;
        }

        public int getQuantity() {
            return quantity;
        }

        public MoneyAmount lineTotal() {
            return unitPrice.multiply(java.math.BigDecimal.valueOf(quantity));
        }
    }
}
