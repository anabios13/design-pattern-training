package com.warehouse.stock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ManagerSmsGateway {
    private final List<String> messages = new ArrayList<>();

    public void notifyLowStock(String managerPhone, String sku, int quantityOnHand) {
        messages.add(managerPhone + ":LOW:" + sku + ":" + quantityOnHand);
    }

    public List<String> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    public void clear() {
        messages.clear();
    }
}
