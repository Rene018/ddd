package com.example.orderddd.domain.model.order;

public enum OrderStatus {
    PENDING,    // recién creado, pendiente de pago
    CONFIRMED,  // pago recibido
    SHIPPED,    // en camino
    DELIVERED,  // entregado
    CANCELLED   // cancelado
}
