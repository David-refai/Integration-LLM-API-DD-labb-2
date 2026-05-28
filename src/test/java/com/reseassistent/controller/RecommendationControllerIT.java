package com.reseassistent.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * E2E Integration Test validating the Reactive Flow from Controller through Service to actual APIs.
 * Note: Since this hits real APIs, ensure application.yml has valid Fallbacks or API Keys.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RecommendationControllerIT {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void getRecommendations_ShouldReturnReactiveResponse() {
        webTestClient.get()
                .uri("/api/recommendations?location=Stockholm")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.city").isEqualTo("Stockholm")
                .jsonPath("$.weather").exists()
                .jsonPath("$.weather.description").isNotEmpty()
                .jsonPath("$.activities").isArray();
    }
}
