package com.microservices.orders.controller;

import com.microservices.orders.client.ServiceClient;
import com.microservices.orders.model.Order;
import com.microservices.orders.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final ServiceClient serviceClient;

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(Map.of(
                "service", "api-orders",
                "version", "1.0.0",
                "endpoints", List.of(
                        "GET  /orders",
                        "GET  /orders?status=PENDING",
                        "GET  /orders/{id}",
                        "GET  /orders/user/{userId}",
                        "POST /orders",
                        "PUT  /orders/{id}/status",
                        "DELETE /orders/{id}"
                ),
                "dependencies", Map.of(
                        "users-service", serviceClient.getUsersServiceHealth(),
                        "products-service", serviceClient.getProductsServiceHealth()
                )
        ));
    }

    @GetMapping("/orders")
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(required = false) String status) {
        List<Order> orders;
        if (status != null && !status.isBlank()) {
            try {
                Order.Status orderStatus = Order.Status.valueOf(status.toUpperCase());
                orders = orderService.findByStatus(orderStatus);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Status inválido. Use: PENDING, PROCESSING, SHIPPED, COMPLETED, CANCELLED"
                ));
            }
        } else {
            orders = orderService.findAll();
        }
        return ResponseEntity.ok(Map.of(
                "service", "api-orders",
                "total", orders.size(),
                "orders", orders
        ));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> getById(@PathVariable Long id) {
        return orderService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/orders/user/{userId}")
    public ResponseEntity<Map<String, Object>> getByUser(@PathVariable Long userId) {
        List<Order> orders = orderService.findByUserId(userId);
        return ResponseEntity.ok(Map.of(
                "userId", userId,
                "totalOrders", orders.size(),
                "orders", orders
        ));
    }

    @PostMapping("/orders")
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> request) {
        if (!request.containsKey("userId") || !request.containsKey("items")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Campos 'userId' e 'items' sao obrigatorios"));
        }
        try {
            Map<String, Object> result = orderService.createOrder(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        if (!body.containsKey("status")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Campo 'status' e obrigatorio"));
        }
        try {
            Order updated = orderService.updateStatus(id, body.get("status"));
            return ResponseEntity.ok(Map.of(
                    "message", "Status atualizado",
                    "order", Map.of("id", updated.getId(), "status", updated.getStatus())
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/orders/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        try {
            orderService.delete(id);
            return ResponseEntity.ok(Map.of("message", "Pedido #" + id + " deletado com sucesso"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
