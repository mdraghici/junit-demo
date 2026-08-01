package com.example.shop;

import java.util.Optional;

/** Port de persistenta. In productie: baza de date. In teste: fake in-memory. */
public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(String id);
}
