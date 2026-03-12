package com.microservices.orders.service;

import com.microservices.orders.client.ServiceClient;
import com.microservices.orders.model.Order;
import com.microservices.orders.model.OrderItem;
import com.microservices.orders.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ServiceClient serviceClient;

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public List<Order> findByStatus(Order.Status status) {
        return orderRepository.findByStatus(status);
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> findByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Cria um pedido validando usuario e produtos via chamadas HTTP
     * aos outros microsservicos.
     */
    @Transactional
    public Map<String, Object> createOrder(Map<String, Object> request) {
        Long userId = Long.valueOf(request.get("userId").toString());

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itemsRequest = (List<Map<String, Object>>) request.get("items");

        if (itemsRequest == null || itemsRequest.isEmpty()) {
            throw new RuntimeException("A lista de items nao pode ser vazia");
        }

        // 1. Valida usuario via users-service
        Map<String, Object> userData = serviceClient.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario " + userId + " nao encontrado"));

        // 2. Monta pedido validando cada produto via products-service
        Order order = new Order();
        order.setUserId(userId);
        order.setNotes((String) request.get("notes"));

        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Map<String, Object> itemReq : itemsRequest) {
            Long productId = Long.valueOf(itemReq.get("productId").toString());
            int quantity = ((Number) itemReq.get("quantity")).intValue();

            if (quantity <= 0) {
                throw new RuntimeException("Quantidade deve ser maior que zero para produto " + productId);
            }

            Map<String, Object> productData = serviceClient.getProductById(productId)
                    .orElseThrow(() -> new RuntimeException("Produto " + productId + " nao encontrado"));

            // Jackson deserializa numeros como Double - usar toString para BigDecimal
            BigDecimal unitPrice = new BigDecimal(productData.get("price").toString());
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
            total = total.add(subtotal);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(productId);
            item.setProductName((String) productData.get("name"));
            item.setQuantity(quantity);
            item.setUnitPrice(unitPrice);
            item.setSubtotal(subtotal);
            items.add(item);
        }

        order.setItems(items);
        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);

        log.info("Pedido #{} criado para userId={}, total=R${}", saved.getId(), userId, total);

        return Map.of(
                "message", "Pedido criado com sucesso",
                "order", Map.of(
                        "id", saved.getId(),
                        "userId", userId,
                        "userName", userData.get("name"),
                        "status", saved.getStatus(),
                        "totalAmount", total,
                        "itemCount", items.size()
                )
        );
    }

    @Transactional
    public Order updateStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido nao encontrado: " + id));
        try {
            order.setStatus(Order.Status.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Status invalido: " + status + ". Use: PENDING, PROCESSING, SHIPPED, COMPLETED, CANCELLED");
        }
        log.info("Status do pedido #{} atualizado para {}", id, status);
        return orderRepository.save(order);
    }

    @Transactional
    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Pedido nao encontrado: " + id);
        }
        orderRepository.deleteById(id);
        log.info("Pedido #{} deletado", id);
    }
}
