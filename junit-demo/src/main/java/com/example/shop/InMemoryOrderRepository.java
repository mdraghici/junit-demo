package com.example.shop;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Implementare reala, dar in-memory. Cand e folosita in teste,
 * joaca rolul de FAKE (implementare functionala simplificata).
 */
public class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, Order> storage = new HashMap<>();

    @Override
    public void save(Order order) {
        storage.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public int count() {
        return storage.size();
    }
}
