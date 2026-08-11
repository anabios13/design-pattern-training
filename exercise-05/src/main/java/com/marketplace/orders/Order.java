package com.marketplace.orders;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Order {
    private final String id;
    private final String customerEmail;
    private final List<OrderLine> lines;
    private OrderStatus status;
    private String trackingNumber;
    private String cancelReason;
    private String returnReason;

    public Order(String id, String customerEmail, List<OrderLine> lines) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id is required");
        }
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException("customerEmail is required");
        }
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("lines are required");
        }
        this.id = id;
        this.customerEmail = customerEmail;
        this.lines = List.copyOf(lines);
        this.status = OrderStatus.NEW;
    }

    public String getId() {
        return id;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public List<OrderLine> getLines() {
        return Collections.unmodifiableList(new ArrayList<>(lines));
    }

    public OrderStatus getStatus() {
        return status;
    }

    void setStatus(OrderStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public String getReturnReason() {
        return returnReason;
    }

    void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public BigDecimal totalAmount() {
        return lines.stream()
                .map(OrderLine::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
