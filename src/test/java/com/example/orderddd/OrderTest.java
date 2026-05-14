package com.example.orderddd;

import com.example.orderddd.domain.model.order.Order;
import com.example.orderddd.domain.model.order.OrderStatus;
import com.example.orderddd.domain.model.shared.Money;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void crearPedidoYAgregarItems() {
        Order order = Order.create("cliente-123");

        order.addItem("prod-1", "Laptop", Money.of(800.0, "USD"), 1);
        order.addItem("prod-2", "Mouse",  Money.of(25.0,  "USD"), 2);

        assertEquals(2, order.getItems().size());
        assertEquals(Money.of(850.0, "USD"), order.total());
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void agregarMismoProductoAumentaCantidad() {
        Order order = Order.create("cliente-123");
        order.addItem("prod-1", "Laptop", Money.of(800.0, "USD"), 1);
        order.addItem("prod-1", "Laptop", Money.of(800.0, "USD"), 2); // mismo producto

        assertEquals(1, order.getItems().size());  // sigue siendo 1 ítem
        assertEquals(3, order.getItems().get(0).getQuantity()); // pero con cantidad 3
    }

    @Test
    void flujoCompleto_PENDING_CONFIRMED_SHIPPED_DELIVERED() {
        Order order = Order.create("cliente-123");
        order.addItem("prod-1", "Teclado", Money.of(50.0, "USD"), 1);

        order.confirm();
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());

        order.ship();
        assertEquals(OrderStatus.SHIPPED, order.getStatus());

        order.deliver();
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void noPuedeConfirmarPedidoVacio() {
        Order order = Order.create("cliente-123");

        assertThrows(IllegalStateException.class, order::confirm);
    }

    @Test
    void noPuedeCancelarPedidoEnviado() {
        Order order = Order.create("cliente-123");
        order.addItem("prod-1", "Monitor", Money.of(300.0, "USD"), 1);
        order.confirm();
        order.ship();

        assertThrows(IllegalStateException.class, order::cancel);
    }

    @Test
    void noPuedeAgregarItemsDespuesDeConfirmar() {
        Order order = Order.create("cliente-123");
        order.addItem("prod-1", "Auriculares", Money.of(99.0, "USD"), 1);
        order.confirm();

        assertThrows(IllegalStateException.class, () ->
            order.addItem("prod-2", "Cable", Money.of(10.0, "USD"), 1)
        );
    }
}
