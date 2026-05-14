package com.example.orderddd.infrastructure.persistence;

import com.example.orderddd.domain.model.order.Order;
import com.example.orderddd.domain.model.order.OrderId;
import com.example.orderddd.domain.repository.OrderRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * ADAPTADOR de infraestructura: implementación concreta del puerto OrderRepository.
 * Aquí podría ser JPA, MongoDB, Redis — el dominio no sabe ni le importa.
 * Para este ejemplo usamos un Map en memoria para simplicidad.
 */
@Repository
public class InMemoryOrderRepository implements OrderRepository {

    private final Map<OrderId, Order> store = new ConcurrentHashMap<>();

    @Override
    public void save(Order order) {
        store.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Order> findByCustomerId(String customerId) {
        return store.values().stream()
            .filter(o -> o.getCustomerId().equals(customerId))
            .collect(Collectors.toList());
    }

    @Override
    public void delete(OrderId id) {
        store.remove(id);
    }
}
