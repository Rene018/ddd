package com.example.orderddd.interfaces.rest;

import com.example.orderddd.application.OrderApplicationService;
import com.example.orderddd.application.command.PlaceOrderCommand;
import com.example.orderddd.domain.model.order.Order;
import com.example.orderddd.domain.model.order.OrderItem;
import com.example.orderddd.domain.model.shared.Money;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;

/**
 * CAPA DE INTERFACES: Adapta HTTP al lenguaje de la aplicación.
 * Solo habla con el Application Service — nunca accede al dominio directamente.
 * Transforma Request DTO → Command → Response DTO.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderApplicationService orderService;

    public OrderController(OrderApplicationService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        var command = new PlaceOrderCommand(
            request.customerId(),
            request.items().stream()
                .map(i -> new PlaceOrderCommand.OrderItemCommand(
                    i.productId(), i.productName(), i.unitPrice(), i.quantity()))
                .toList()
        );

        var orderId = orderService.placeOrder(command);
        var order = orderService.getOrder(orderId.toString());
        return ResponseEntity
            .created(URI.create("/api/orders/" + orderId))
            .body(toResponse(order));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(toResponse(orderService.getOrder(orderId)));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderResponse>> getByCustomer(@PathVariable String customerId) {
        var orders = orderService.getOrdersByCustomer(customerId).stream()
            .map(this::toResponse)
            .toList();
        return ResponseEntity.ok(orders);
    }

    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<Void> confirmOrder(@PathVariable String orderId) {
        orderService.confirmOrder(orderId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable String orderId) {
        orderService.cancelOrder(orderId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{orderId}/price")
    public ResponseEntity<PriceResponse> getFinalPrice(@PathVariable String orderId) {
        Money price = orderService.calculateFinalPrice(orderId);
        return ResponseEntity.ok(new PriceResponse(price.getAmount(), price.getCurrency().getCurrencyCode()));
    }

    @ExceptionHandler(OrderApplicationService.OrderNotFoundException.class)
    public ResponseEntity<String> handleNotFound(OrderApplicationService.OrderNotFoundException ex) {
        return ResponseEntity.notFound().build();
    }

    // ── DTOs de la capa de interfaces (distintos a los del dominio) ───────────

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
            order.getId().toString(),
            order.getCustomerId(),
            order.getStatus().name(),
            order.getItems().stream().map(i -> new ItemResponse(
                i.getProductId(), i.getProductName(),
                i.getUnitPrice().getAmount(), i.getQuantity(), i.subtotal().getAmount()
            )).toList(),
            order.total().getAmount(),
            order.getCreatedAt()
        );
    }

    record CreateOrderRequest(String customerId, List<ItemRequest> items) {}
    record ItemRequest(String productId, String productName, BigDecimal unitPrice, int quantity) {}
    record OrderResponse(String id, String customerId, String status, List<ItemResponse> items,
                         BigDecimal total, Instant createdAt) {}
    record ItemResponse(String productId, String productName, BigDecimal unitPrice,
                        int quantity, BigDecimal subtotal) {}
    record PriceResponse(BigDecimal amount, String currency) {}
}
