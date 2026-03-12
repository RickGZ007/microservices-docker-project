package com.microservices.orders.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${services.users-url}")
    private String usersServiceUrl;

    @Value("${services.products-url}")
    private String productsServiceUrl;

    @Bean("usersWebClient")
    public WebClient usersWebClient(WebClient.Builder builder) {
        return builder
                .baseUrl(usersServiceUrl)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Bean("productsWebClient")
    public WebClient productsWebClient(WebClient.Builder builder) {
        return builder
                .baseUrl(productsServiceUrl)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
