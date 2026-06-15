package com.reseassistent.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.reseassistent.client.dto.ActivityApiResponse;
import com.reseassistent.exception.CityNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
    private final String apiKey;

    public ActivityApiClient(WebClient activityWebClient, @Value("${api.activity.key}") String apiKey) {
        this.activityWebClient = activityWebClient;
        this.apiKey = apiKey;
    }

    /**
     * Använd WebClient mot ett API för intressepunkter.
     * Här kombinerar vi Geocoding (för att få X/Y koordinater) och Places (för att få aktiviteter) reaktivt!
     */
    @Retry(name = "activityApi", fallbackMethod = "activityFallback")
    @CircuitBreaker(name = "activityApi", fallbackMethod = "activityFallback")
    public Mono<ActivityApiResponse> getActivities(String city, String category) {
        // 1. Hämta koordinater (lat/lon) via Geocoding API (format=json för enklare parsing)
        String geocodeUrl = "https://api.geoapify.com/v1/geocode/search?text={city}&format=json&apiKey={apiKey}";

        return activityWebClient.get()
                .uri(geocodeUrl, city, apiKey)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .flatMap(jsonNode -> {
                    JsonNode results = jsonNode.path("results");
                    if (results.isArray() && !results.isEmpty()) {
                        double lon = results.get(0).path("lon").asDouble();
                        double lat = results.get(0).path("lat").asDouble();
                        
                        log.info("Hittade koordinater för {}: lat={}, lon={}", city, lat, lon);

                        // 2. Använd koordinaterna för att söka efter aktiviteter med en radie på 5km (5000m)
                        return activityWebClient.get()
                                .uri(uriBuilder -> uriBuilder
                                        .path("/places")
                                        .queryParam("categories", category)
                                        .queryParam("filter", "circle:" + lon + "," + lat + ",5000") 
                                        .queryParam("limit", 5)
                                        .queryParam("apiKey", apiKey) 
                                        .build())
                                .retrieve()
                                .bodyToMono(ActivityApiResponse.class);
                    } else {
                        // Om staden inte hittas triggar vi ett fel som CircuitBreaker fångar!
                        return Mono.error(new CityNotFoundException(city));
                    }
                });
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
