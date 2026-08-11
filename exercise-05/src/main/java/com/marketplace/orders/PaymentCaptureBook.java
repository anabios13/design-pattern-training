package com.marketplace.orders;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PaymentCaptureBook {
    private final Map<String, CaptureRecord> captures = new HashMap<>();
    private final List<String> refunds = new ArrayList<>();

    public void markAuthorized(String orderId, BigDecimal amount) {
        captures.put(orderId, new CaptureRecord(orderId, amount, false, false));
    }

    public void markCaptured(String orderId) {
        CaptureRecord existing = captures.get(orderId);
        if (existing == null) {
            throw new IllegalStateException("no authorization for " + orderId);
        }
        captures.put(orderId, new CaptureRecord(orderId, existing.amount(), true, false));
    }

    public void markRefunded(String orderId) {
        CaptureRecord existing = captures.get(orderId);
        if (existing == null) {
            throw new IllegalStateException("no capture record for " + orderId);
        }
        captures.put(orderId, new CaptureRecord(orderId, existing.amount(), existing.captured(), true));
        refunds.add(orderId);
    }

    public boolean isAuthorized(String orderId) {
        CaptureRecord record = captures.get(orderId);
        return record != null;
    }

    public boolean isCaptured(String orderId) {
        CaptureRecord record = captures.get(orderId);
        return record != null && record.captured();
    }

    public boolean isRefunded(String orderId) {
        CaptureRecord record = captures.get(orderId);
        return record != null && record.refunded();
    }

    public CaptureRecord get(String orderId) {
        return captures.get(orderId);
    }

    public List<String> getRefunds() {
        return Collections.unmodifiableList(refunds);
    }

    public void clear() {
        captures.clear();
        refunds.clear();
    }

    public record CaptureRecord(String orderId, BigDecimal amount, boolean captured, boolean refunded) {
    }
}
