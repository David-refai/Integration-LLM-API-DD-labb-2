package com.reseassistent.client;

import com.reseassistent.client.dto.WeatherApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * STEG 2: Sekundär: Väder-API
 */
@Component
public class WeatherApiClient {

    private final WebClient weatherWebClient;
    private final String apiKey;

    public WeatherApiClient(WebClient weatherWebClient, @Value("${api.weather.key}") String apiKey) {
        this.weatherWebClient = weatherWebClient;
        this.apiKey = apiKey;
    }

    /**
     * Implementera icke-blockerande anrop med Spring WebClient.
     * Autentisering: API-nyckeln skickas osäkert som en Query Parameter i URL:en.
     */
    public Mono<WeatherApiResponse> getCurrentWeather(String city) {
        return weatherWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/current.json")
                        .queryParam("key", apiKey)
                        .queryParam("q", city)
                        .build())
                .retrieve()
                .bodyToMono(WeatherApiResponse.class);
    }
}
