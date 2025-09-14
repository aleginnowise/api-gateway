package com.internship.api_gateway.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

class TokenValidationFilterTest {
    @Test
    void permitsWhitelistAndRejectsMissingToken() {
        WebClient client = WebClient.builder().exchangeFunction(stubSuccess()).build();
        TokenValidationFilter filter = new TokenValidationFilter("/auth/login,/auth/register", "http://localhost/auth/validate", client);
        WebTestClient.bindToWebHandler((exchange) -> Mono.empty())
                .webFilter((exchange, chain) -> filter.filter(exchange, chain))
                .build()
                .get().uri("/auth/login")
                .exchange()
                .expectStatus().isOk();
        WebTestClient.bindToWebHandler((exchange) -> Mono.empty())
                .webFilter((exchange, chain) -> filter.filter(exchange, chain))
                .build()
                .get().uri("/orders")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    private ExchangeFunction stubSuccess() {
        return request -> Mono.just(ClientResponse.create(HttpStatus.OK)
                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body("{\"valid\":true,\"sub\":\"u\"}")
                .build());
    }
}