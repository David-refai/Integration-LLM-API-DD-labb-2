package com.reseassistent.client;

import com.reseassistent.client.dto.ActivityApiResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * STEG 3: Primär: Aktivitets-API
 */
@Component
public class ActivityApiClient {

    private final WebClient activityWebClient;

    public ActivityApiClient(WebClient activityWebClient) {
        this.activityWebClient = activityWebClient;
    }

    /**
     * Använd WebClient mot ett API för intressepunkter.
     * Autentisering sker via global header (Bearer Token) konfigurerad i WebClientConfig.
     */
    public Mono<ActivityApiResponse> getActivities(String city, String category) {
        // Observera: Geoapify kräver vanligtvis lat/lon, men för detta labb kan vi antingen
        // 1. Göra en geocoding först.
        // 2. Använda en mockad / förenklad request.
        // Här gör vi en förenklad implementation. Om Geoapify kräver specifika parametrar
        // justeras uriBuilder nedan.
        
        return activityWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/places")
                        // En riktig implementering skulle antingen kräva geocoding av 'city' 
                        // till lat/lon eller söka via fritext.
                        .queryParam("categories", category)
                        .queryParam("filter", "place:" + city) // Förenklad filter-parameter
                        .queryParam("limit", 5)
                        .build())
                .retrieve()
                .bodyToMono(ActivityApiResponse.class);
    }
}
