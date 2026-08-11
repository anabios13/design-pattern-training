package com.warehouse.stock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProcurementService {
    private final List<ReorderRequest> requests = new ArrayList<>();

    public void requestReorder(String sku, int quantity, int currentQuantity) {
        requests.add(new ReorderRequest(sku, quantity, currentQuantity));
    }

    public List<ReorderRequest> getRequests() {
        return Collections.unmodifiableList(requests);
    }

    public void clear() {
        requests.clear();
    }

    public record ReorderRequest(String sku, int quantity, int currentQuantity) {
    }
}
