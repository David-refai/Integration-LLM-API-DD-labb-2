package com.reseassistent.client;

import com.reseassistent.client.dto.ActivityApiResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

/**
 * STEG 3: Primär: Aktivitets-API
 * STEG 4 & 5: Resiliens och Fallback (Aktivitet)
 */
@Component
@Slf4j
public class ActivityApiClient {

    private final WebClient activityWebClient;

    public ActivityApiClient(WebClient activityWebClient) {
        this.activityWebClient = activityWebClient;
    }

    /**
     * Använd WebClient mot ett API för intressepunkter.
     * Autentisering sker via global header (Bearer Token) konfigurerad i WebClientConfig.
     */
    @Retry(name = "activityApi", fallbackMethod = "activityFallback")
    @CircuitBreaker(name = "activityApi", fallbackMethod = "activityFallback")
    public Mono<ActivityApiResponse> getActivities(String city, String category) {
        return activityWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/places")
                        .queryParam("categories", category)
                        .queryParam("filter", "place:" + city)
                        .queryParam("limit", 5)
                        .build())
                .retrieve()
                .bodyToMono(ActivityApiResponse.class);
    }

    /**
     * STEG 5: Aktivitets-Fallback
     * Om Aktivitets-API:et misslyckas, returnera en hårdkodad lista med standardaktiviteter.
     */
    public Mono<ActivityApiResponse> activityFallback(String city, String category, Throwable t) {
        log.error("Aktivitets-API misslyckades eller kretsen är OPEN. Fel: {}. Returnerar fallback-lista.", t.getMessage());

        ActivityApiResponse fallbackResponse = new ActivityApiResponse();
        List<ActivityApiResponse.Feature> features = new ArrayList<>();

        // Skapa en standardaktivitet
        ActivityApiResponse.Feature feature = new ActivityApiResponse.Feature();
        ActivityApiResponse.Properties props = new ActivityApiResponse.Properties();
        props.setName("Centralparken (Standardtips)");
        props.setFormatted("Centrala " + city);
        props.setCategories(List.of("Måste-se Sevärdhet"));
        feature.setProperties(props);
        
        features.add(feature);
        fallbackResponse.setFeatures(features);

        return Mono.just(fallbackResponse);
    }
}
