package com.reseassistent.service;

import com.reseassistent.client.ActivityApiClient;
import com.reseassistent.client.WeatherApiClient;
import com.reseassistent.client.dto.ActivityApiResponse;
import com.reseassistent.client.dto.WeatherApiResponse;
import com.reseassistent.model.ActivityDto;
import com.reseassistent.model.RecommendationResponse;
import com.reseassistent.model.WeatherDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * STEG 2 & 3: API-Integrationer
 * Integrerar Väder-API och Aktivitets-API via asynkrona WebClient-anrop.
 */
@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private final WeatherApiClient weatherApiClient;
    private final ActivityApiClient activityApiClient;

    @Override
    public Mono<RecommendationResponse> getRecommendationsForCity(String city) {
        
        // 1. Hämta väder asynkront
        return weatherApiClient.getCurrentWeather(city)
                .flatMap(weatherResp -> {
                    // Mappa till vår interna WeatherDto
                    WeatherDto weatherDto = WeatherDto.builder()
                            .description(weatherResp.getCurrent().getCondition().getText())
                            .temperature(weatherResp.getCurrent().getTemp_c())
                            .build();

                    // 2. Anpassa sökning efter aktuellt väder (Steg 3)
                    String category = determineCategoryBasedOnWeather(weatherDto.getDescription());

                    // 3. Hämta aktiviteter asynkront baserat på vädret
                    return activityApiClient.getActivities(city, category)
                            .map(activityResp -> {
                                List<ActivityDto> activities = mapToActivityDtos(activityResp);
                                
                                // Bygg ihop slutgiltig respons
                                return RecommendationResponse.builder()
                                        .city(city)
                                        .weather(weatherDto)
                                        .activities(activities)
                                        .build();
                            });
                });
    }

    /**
     * Hjälpmetod för att avgöra vilken typ av aktiviteter som ska sökas.
     */
    private String determineCategoryBasedOnWeather(String weatherDescription) {
        String desc = weatherDescription.toLowerCase();
        if (desc.contains("rain") || desc.contains("snow") || desc.contains("regn") || desc.contains("snö")) {
            return "entertainment.museum"; // Sök efter museum om det regnar
        } else {
            return "tourism.sights"; // Sök efter sevärdheter/parker om det är fint väder
        }
    }

    /**
     * Hjälpmetod för att mappa Geoapify's respons till vår interna ActivityDto.
     */
    private List<ActivityDto> mapToActivityDtos(ActivityApiResponse response) {
        if (response == null || response.getFeatures() == null) {
            return Collections.emptyList();
        }
        
        return response.getFeatures().stream()
                .map(feature -> {
                    ActivityApiResponse.Properties props = feature.getProperties();
                    return ActivityDto.builder()
                            .name(props.getName() != null ? props.getName() : "Okänd aktivitet")
                            .address(props.getFormatted())
                            .type(props.getCategories() != null && !props.getCategories().isEmpty() 
                                    ? props.getCategories().get(0) : "Sevärdhet")
                            .build();
                })
                .collect(Collectors.toList());
    }
}
