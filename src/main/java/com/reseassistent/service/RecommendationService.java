package com.reseassistent.service;

import com.reseassistent.model.RecommendationResponse;
import reactor.core.publisher.Mono;

/**
 * STEG 1: Setup & API-design
 * Interface för tjänsten som orkestrerar datainsamlingen från externa API:er.
 */
public interface RecommendationService {
    
    /**
     * Hämtar en rekommendation för en specifik stad.
     * Vi returnerar Mono eftersom vi kommer att använda asynkrona 
     * anrop med Spring WebFlux (WebClient) i senare steg.
     *
     * @param city staden att hämta rekommendationer för
     * @return asynkront svar med väder och aktiviteter
     */
    Mono<RecommendationResponse> getRecommendationsForCity(String city);
}
