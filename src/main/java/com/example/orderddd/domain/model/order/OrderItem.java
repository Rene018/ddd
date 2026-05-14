package com.example.orderddd.domain.model.order;

import com.example.orderddd.domain.model.shared.Money;

import java.util.Objects;
import java.util.UUID;

/**
 * ENTIDAD dentro del agregado Order.
 * Solo existe y tiene sentido dentro de un Order — no se accede directo desde afuera.
 */
public class OrderItem {

    private final UUID id;
    private final String productId;
    private final String productName;
    private final Money unitPrice;
    private int quantity;

    public OrderItem(String productId, String productName, Money unitPrice, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        this.id = UUID.randomUUID();
        this.productId = Objects.requireNonNull(productId);
        this.productName = Objects.requireNonNull(productName);
        this.unitPrice = Objects.requireNonNull(unitPrice);
        this.quantity = quantity;
    }

    public Money subtotal() {
        return unitPrice.multiply(quantity);
    }

    public void increaseQuantity(int extra) {
        if (extra <= 0) throw new IllegalArgumentException("Extra debe ser positivo");
        this.quantity += extra;
    }

    public UUID getId() { return id; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public Money getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
}
