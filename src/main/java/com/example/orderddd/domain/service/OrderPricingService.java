package com.example.orderddd.domain.service;

import com.example.orderddd.domain.model.order.Order;
import com.example.orderddd.domain.model.shared.Money;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * DOMAIN SERVICE: Lógica de negocio que NO pertenece a una sola entidad.
 * El descuento por volumen involucra reglas de negocio puras — no infraestructura.
 * No tiene estado propio.
 */
@Service
public class OrderPricingService {

    private static final Money FREE_SHIPPING_THRESHOLD = Money.of(100.0, "USD");
    private static final Money SHIPPING_COST = Money.of(9.99, "USD");

    public Money calculateShipping(Order order) {
        return order.total().isGreaterThan(FREE_SHIPPING_THRESHOLD)
            ? Money.of(BigDecimal.ZERO, "USD")
            : SHIPPING_COST;
    }

    public Money calculateDiscount(Order order) {
        int itemCount = order.getItems().stream().mapToInt(i -> i.getQuantity()).sum();

        // Regla: 10% de descuento si hay más de 5 unidades en total
        if (itemCount > 5) {
            BigDecimal discountRate = BigDecimal.valueOf(0.10);
            return Money.of(order.total().getAmount().multiply(discountRate), "USD");
        }
        return Money.of(BigDecimal.ZERO, "USD");
    }

    public Money calculateFinalPrice(Order order) {
        return order.total()
            .add(calculateShipping(order))
            .add(calculateDiscount(order).multiply(-1)); // resta descuento — simplificado
    }
}
