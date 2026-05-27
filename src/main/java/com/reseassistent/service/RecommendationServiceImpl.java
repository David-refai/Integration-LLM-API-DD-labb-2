package com.reseassistent.service;

import com.reseassistent.model.ActivityDto;
import com.reseassistent.model.RecommendationResponse;
import com.reseassistent.model.WeatherDto;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * STEG 1: Setup & API-design
 * Initial implementation av RecommendationService. 
 * Denna kommer att utökas i Steg 2 & 3 med faktiska WebClient anrop.
 */
@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Override
    public Mono<RecommendationResponse> getRecommendationsForCity(String city) {
        // För nu (Steg 1) mockar vi datan för att säkerställa att endpointen och DTOs fungerar.
        
        WeatherDto mockWeather = WeatherDto.builder()
                .description("Mockat väder för " + city)
                .temperature(20.0)
                .build();
                
        ActivityDto mockActivity = ActivityDto.builder()
                .name("Mockad Aktivitet")
                .type("Sightseeing")
                .address("Testgatan 1, " + city)
                .build();
                
        RecommendationResponse response = RecommendationResponse.builder()
                .city(city)
                .weather(mockWeather)
                .activities(List.of(mockActivity))
                .build();
                
        return Mono.just(response);
    }
}
