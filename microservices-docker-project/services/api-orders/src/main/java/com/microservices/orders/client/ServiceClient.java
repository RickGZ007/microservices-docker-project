package com.microservices.orders.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;
import java.util.Optional;

@Component
@Slf4j
public class ServiceClient {

    private final WebClient usersClient;
    private final WebClient productsClient;

    public ServiceClient(
            @Qualifier("usersWebClient") WebClient usersClient,
            @Qualifier("productsWebClient") WebClient productsClient) {
        this.usersClient = usersClient;
        this.productsClient = productsClient;
    }

    /**
     * Busca um usuário pelo ID no users-service.
     */
    @SuppressWarnings("unchecked")
    public Optional<Map<String, Object>> getUserById(Long userId) {
        try {
            Map<String, Object> user = usersClient.get()
                    .uri("/users/{id}", userId)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            return Optional.ofNullable(user);
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Usuário {} não encontrado no users-service", userId);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Erro ao chamar users-service para userId {}: {}", userId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Busca um produto pelo ID no products-service.
     */
    @SuppressWarnings("unchecked")
    public Optional<Map<String, Object>> getProductById(Long productId) {
        try {
            Map<String, Object> product = productsClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            return Optional.ofNullable(product);
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Produto {} não encontrado no products-service", productId);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Erro ao chamar products-service para productId {}: {}", productId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Verifica saúde do users-service.
     */
    @SuppressWarnings("unchecked")
    public String getUsersServiceHealth() {
        try {
            Map<String, Object> health = usersClient.get()
                    .uri("/actuator/health")
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            return health != null ? (String) health.get("status") : "DOWN";
        } catch (Exception e) {
            return "UNREACHABLE";
        }
    }

    /**
     * Verifica saúde do products-service.
     */
    @SuppressWarnings("unchecked")
    public String getProductsServiceHealth() {
        try {
            Map<String, Object> health = productsClient.get()
                    .uri("/actuator/health")
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            return health != null ? (String) health.get("status") : "DOWN";
        } catch (Exception e) {
            return "UNREACHABLE";
        }
    }
}
