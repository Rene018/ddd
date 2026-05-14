package com.example.orderddd.application;

import com.example.orderddd.application.command.PlaceOrderCommand;
import com.example.orderddd.domain.model.order.Order;
import com.example.orderddd.domain.model.order.OrderId;
import com.example.orderddd.domain.model.shared.Money;
import com.example.orderddd.domain.repository.OrderRepository;
import com.example.orderddd.domain.service.OrderPricingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * APPLICATION SERVICE: Orquesta el flujo de un caso de uso.
 * NO contiene lógica de negocio — solo coordina dominio + infraestructura.
 * Cada método es un caso de uso de la aplicación.
 */
@Service
@Transactional
public class OrderApplicationService {

    private final OrderRepository orderRepository;
    private final OrderPricingService pricingService;

    public OrderApplicationService(OrderRepository orderRepository, OrderPricingService pricingService) {
        this.orderRepository = orderRepository;
        this.pricingService = pricingService;
    }

    // ── Caso de uso: Crear un pedido ──────────────────────────────────────────

    public OrderId placeOrder(PlaceOrderCommand command) {
        Order order = Order.create(command.customerId());

        for (PlaceOrderCommand.OrderItemCommand item : command.items()) {
            order.addItem(
                item.productId(),
                item.productName(),
                Money.of(item.unitPrice(), "USD"),
                item.quantity()
            );
        }

        orderRepository.save(order);
        return order.getId();
    }

    // ── Caso de uso: Confirmar un pedido ──────────────────────────────────────

    public void confirmOrder(String orderId) {
        Order order = findOrThrow(orderId);
        order.confirm();
        orderRepository.save(order);
    }

    // ── Caso de uso: Cancelar un pedido ───────────────────────────────────────

    public void cancelOrder(String orderId) {
        Order order = findOrThrow(orderId);
        order.cancel();
        orderRepository.save(order);
    }

    // ── Caso de uso: Consultar pedidos de un cliente ──────────────────────────

    @Transactional(readOnly = true)
    public List<Order> getOrdersByCustomer(String customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public Order getOrder(String orderId) {
        return findOrThrow(orderId);
    }

    @Transactional(readOnly = true)
    public Money calculateFinalPrice(String orderId) {
        Order order = findOrThrow(orderId);
        return pricingService.calculateFinalPrice(order);
    }

    private Order findOrThrow(String orderId) {
        return orderRepository.findById(OrderId.of(orderId))
            .orElseThrow(() -> new OrderNotFoundException("Pedido no encontrado: " + orderId));
    }

    public static class OrderNotFoundException extends RuntimeException {
        public OrderNotFoundException(String msg) { super(msg); }
    }
}
