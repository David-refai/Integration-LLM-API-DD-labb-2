package com.reseassistent.client;

import com.reseassistent.client.dto.WeatherApiResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * STEG 2: Sekundär: Väder-API
 * STEG 4 & 5: Resiliens och Fallback (Väder)
 */
@Component
@Slf4j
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
    @Retry(name = "weatherApi", fallbackMethod = "weatherFallback")
    @CircuitBreaker(name = "weatherApi", fallbackMethod = "weatherFallback")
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

    /**
     * STEG 5: Väder-Fallback
     * Om anropet till Väder-API:et misslyckas, returnera ett standardväder ("Soligt").
     */
    public Mono<WeatherApiResponse> weatherFallback(String city, Throwable t) {
        log.warn("Väder-API misslyckades för staden {}. Felet var: {}. Returnerar fallback 'Soligt'.", city, t.getMessage());
        
        WeatherApiResponse fallbackResponse = new WeatherApiResponse();
        WeatherApiResponse.Current current = new WeatherApiResponse.Current();
        WeatherApiResponse.Condition condition = new WeatherApiResponse.Condition();
        
        condition.setText("Soligt");
        current.setTemp_c(20.0);
        current.setCondition(condition);
        fallbackResponse.setCurrent(current);
        
        return Mono.just(fallbackResponse);
    }
}
