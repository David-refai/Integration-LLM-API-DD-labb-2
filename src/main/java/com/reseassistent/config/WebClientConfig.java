package com.reseassistent.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * STEG 2 & 3: API-Integrationer
 * Konfiguration av WebClient för att kommunicera med externa API:er.
 */
@Configuration
public class WebClientConfig {

    @Value("${api.weather.base-url}")
    private String weatherApiBaseUrl;

    @Value("${api.activity.base-url}")
    private String activityApiBaseUrl;

    @Value("${api.activity.key}")
    private String activityApiKey;

    /**
     * WebClient för Väder-API.
     * (Autentisering med Query Parameter hanteras i klient-klassen).
     */
    @Bean
    public WebClient weatherWebClient() {
        return WebClient.builder()
                .baseUrl(weatherApiBaseUrl)
                .build();
    }

    /**
     * WebClient för Aktivitets-API (t.ex. Geoapify).
     * STEG 3: Autentisering - Implementera säker, header-baserad metod med Bearer Token.
     */
    @Bean
    public WebClient activityWebClient() {
        return WebClient.builder()
                .baseUrl(activityApiBaseUrl)
                // Lägg till Authorization header globalt för denna WebClient
                .defaultHeader("Authorization", "Bearer " + activityApiKey)
                .build();
    }
}
