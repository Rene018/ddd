package com.example.orderddd.domain.model.order;

import java.util.Objects;
import java.util.UUID;

/**
 * VALUE OBJECT: Identidad del agregado Order.
 * Envolver el UUID en un tipo propio evita pasar IDs equivocados (e.g., CustomerId en lugar de OrderId).
 */
public final class OrderId {

    private final UUID value;

    private OrderId(UUID value) {
        this.value = Objects.requireNonNull(value);
    }

    public static OrderId generate() {
        return new OrderId(UUID.randomUUID());
    }

    public static OrderId of(String uuid) {
        return new OrderId(UUID.fromString(uuid));
    }

    public UUID getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderId id)) return false;
        return value.equals(id.value);
    }

    @Override
    public int hashCode() { return Objects.hash(value); }

    @Override
    public String toString() { return value.toString(); }
}
