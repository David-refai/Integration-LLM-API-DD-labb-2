package com.reseassistent.controller;

import com.reseassistent.model.RecommendationResponse;
import com.reseassistent.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * STEG 1: REST Endpoint
 * Central ändpunkt för klienter: GET /api/recommendations?location={city}
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    /**
     * Hanterar förfrågningar för rekommendationer baserat på en stad.
     * 
     * @param city namnet på staden (mappas från query-parametern "location")
     * @return en asynkron (Mono) RecommendationResponse
     */
    @GetMapping("/recommendations")
    public Mono<RecommendationResponse> getRecommendations(@RequestParam("location") String city) {
        return recommendationService.getRecommendationsForCity(city);
    }
}
