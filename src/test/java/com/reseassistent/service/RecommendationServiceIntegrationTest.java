package com.reseassistent.service;

import com.reseassistent.model.RecommendationResponse;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import reactor.test.StepVerifier;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * STEG 6: Testning och Verifiering
 * Använder MockWebServer för att bevisa att Circuit Breaker & Fallbacks fungerar.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class RecommendationServiceIntegrationTest {

    private static MockWebServer weatherMockServer;
    private static MockWebServer activityMockServer;

    @Autowired
    private RecommendationService recommendationService;

    @BeforeAll
    static void setUp() throws IOException {
        weatherMockServer = new MockWebServer();
        weatherMockServer.start();

        activityMockServer = new MockWebServer();
        activityMockServer.start();
    }

    @AfterAll
    static void tearDown() throws IOException {
        weatherMockServer.shutdown();
        activityMockServer.shutdown();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("api.weather.base-url", () -> weatherMockServer.url("/").toString());
        registry.add("api.activity.base-url", () -> activityMockServer.url("/").toString());
    }

    @Test
    void testFallbackOnNetworkErrorOr5xx() {
        // STEG 6: Simulerade Nätverksfel
        // Konfigurera MockWebServer för att kasta 500 Internal Server Error
        // Eftersom vi har konfigurerat Retry med maxAttempts: 3, lägger vi till tre 500-svar.
        
        weatherMockServer.enqueue(new MockResponse().setResponseCode(500));
        weatherMockServer.enqueue(new MockResponse().setResponseCode(500));
        weatherMockServer.enqueue(new MockResponse().setResponseCode(500));

        activityMockServer.enqueue(new MockResponse().setResponseCode(500));
        activityMockServer.enqueue(new MockResponse().setResponseCode(500));
        activityMockServer.enqueue(new MockResponse().setResponseCode(500));

        // Anropa vår metod asynkront och verifiera med StepVerifier
        StepVerifier.create(recommendationService.getRecommendationsForCity("Stockholm"))
                .assertNext(response -> {
                    // STEG 6: Bevisa att Fallback-metoder returnerar korrekt reservdata (Negativa tester)
                    
                    // Verifiera Väder-Fallback
                    assertNotNull(response.getWeather());
                    assertEquals("Soligt", response.getWeather().getDescription());
                    assertEquals(20.0, response.getWeather().getTemperature());

                    // Verifiera Aktivitets-Fallback
                    assertNotNull(response.getActivities());
                    assertEquals(1, response.getActivities().size());
                    assertEquals("Centralparken (Standardtips)", response.getActivities().get(0).getName());
                })
                .verifyComplete();
    }
}
