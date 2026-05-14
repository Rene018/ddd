package com.example.orderddd.application.command;

import java.math.BigDecimal;
import java.util.List;

/**
 * COMMAND: Objeto inmutable que representa la intención del usuario.
 * No contiene lógica — solo datos. Viene de la capa de interfaces (REST, CLI, etc.).
 */
public record PlaceOrderCommand(
    String customerId,
    List<OrderItemCommand> items
) {
    public record OrderItemCommand(
        String productId,
        String productName,
        BigDecimal unitPrice,
        int quantity
    ) {}
}
