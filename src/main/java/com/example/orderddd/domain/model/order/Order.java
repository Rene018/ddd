package com.example.orderddd.domain.model.order;

import com.example.orderddd.domain.model.shared.Money;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * AGGREGATE ROOT: Order es el punto de entrada para todo lo relacionado con un pedido.
 * Nadie toca OrderItem directamente — toda modificación pasa por aquí.
 * El agregado protege sus invariantes de negocio:
 *   - No se pueden agregar ítems a un pedido cancelado o entregado.
 *   - Un pedido vacío no puede confirmarse.
 *   - Los estados siguen una secuencia válida.
 */
public class Order {

    private final OrderId id;
    private final String customerId;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final Instant createdAt;

    // Constructor privado — la creación pasa por el factory method
    private Order(OrderId id, String customerId) {
        this.id = Objects.requireNonNull(id);
        this.customerId = Objects.requireNonNull(customerId);
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.createdAt = Instant.now();
    }

    // ── Factory method ────────────────────────────────────────────────────────
    public static Order create(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("customerId es obligatorio");
        }
        return new Order(OrderId.generate(), customerId);
    }

    // ── Comportamiento de negocio (el corazón de DDD) ─────────────────────────

    public void addItem(String productId, String productName, Money unitPrice, int quantity) {
        assertEditable();

        // Regla de negocio: si el producto ya está, aumenta cantidad
        items.stream()
            .filter(i -> i.getProductId().equals(productId))
            .findFirst()
            .ifPresentOrElse(
                existing -> existing.increaseQuantity(quantity),
                () -> items.add(new OrderItem(productId, productName, unitPrice, quantity))
            );
    }

    public void confirm() {
        if (items.isEmpty()) {
            throw new IllegalStateException("No se puede confirmar un pedido sin ítems");
        }
        assertStatus(OrderStatus.PENDING, "confirmar");
        this.status = OrderStatus.CONFIRMED;
    }

    public void ship() {
        assertStatus(OrderStatus.CONFIRMED, "enviar");
        this.status = OrderStatus.SHIPPED;
    }

    public void deliver() {
        assertStatus(OrderStatus.SHIPPED, "entregar");
        this.status = OrderStatus.DELIVERED;
    }

    public void cancel() {
        if (status == OrderStatus.DELIVERED || status == OrderStatus.SHIPPED) {
            throw new IllegalStateException("No se puede cancelar un pedido ya enviado o entregado");
        }
        this.status = OrderStatus.CANCELLED;
    }

    public Money total() {
        return items.stream()
            .map(OrderItem::subtotal)
            .reduce(Money.of(0, "USD"), Money::add);
    }

    // ── Guards privados ───────────────────────────────────────────────────────

    private void assertEditable() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Solo se pueden modificar pedidos en estado PENDING");
        }
    }

    private void assertStatus(OrderStatus expected, String action) {
        if (this.status != expected) {
            throw new IllegalStateException(
                String.format("Para %s el pedido debe estar en %s, pero está en %s", action, expected, status)
            );
        }
    }

    // ── Getters (sin setters — el estado cambia solo por comportamiento) ──────

    public OrderId getId() { return id; }
    public String getCustomerId() { return customerId; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
}
