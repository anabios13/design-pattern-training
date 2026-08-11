package com.marketplace.orders;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class OrderRepository {
    private final Map<String, Order> orders = new HashMap<>();

    public void save(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order is required");
        }
        orders.put(order.getId(), order);
    }

    public Optional<Order> findById(String id) {
        return Optional.ofNullable(orders.get(id));
    }

    public boolean exists(String id) {
        return orders.containsKey(id);
    }

    public int size() {
        return orders.size();
    }

    public void clear() {
        orders.clear();
    }
}
