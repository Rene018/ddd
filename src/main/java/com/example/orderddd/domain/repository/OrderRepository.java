package com.example.orderddd.domain.repository;

import com.example.orderddd.domain.model.order.Order;
import com.example.orderddd.domain.model.order.OrderId;

import java.util.List;
import java.util.Optional;

/**
 * PUERTO (Port) del dominio — interfaz pura sin ninguna dependencia de infraestructura.
 * El dominio define QUÉ necesita; la infraestructura define CÓMO lo guarda.
 * Esto es el patrón Ports & Adapters (Hexagonal Architecture).
 */
public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(OrderId id);
    List<Order> findByCustomerId(String customerId);
    void delete(OrderId id);
}
