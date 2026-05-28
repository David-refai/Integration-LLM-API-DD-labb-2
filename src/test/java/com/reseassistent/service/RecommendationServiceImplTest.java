package com.reseassistent.service;

import com.reseassistent.client.ActivityApiClient;
import com.reseassistent.client.WeatherApiClient;
import com.reseassistent.client.dto.ActivityApiResponse;
import com.reseassistent.client.dto.WeatherApiResponse;
import com.reseassistent.model.RecommendationResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceImplTest {

    @Mock
    private WeatherApiClient weatherApiClient;

    @Mock
    private ActivityApiClient activityApiClient;

    @InjectMocks
    private RecommendationServiceImpl recommendationService;

    @Test
    void getRecommendationsForCity_SunnyWeather_ShouldReturnSights() {
        // Arrange
        String city = "Stockholm";
        
        WeatherApiResponse mockWeatherResp = mock(WeatherApiResponse.class);
        WeatherApiResponse.Current mockCurrent = mock(WeatherApiResponse.Current.class);
        WeatherApiResponse.Condition mockCondition = mock(WeatherApiResponse.Condition.class);
        
        when(mockWeatherResp.getCurrent()).thenReturn(mockCurrent);
        when(mockCurrent.getCondition()).thenReturn(mockCondition);
        when(mockCondition.getText()).thenReturn("Sunny");
        when(mockCurrent.getTemp_c()).thenReturn(20.0);

        ActivityApiResponse mockActivityResp = mock(ActivityApiResponse.class);
        when(mockActivityResp.getFeatures()).thenReturn(java.util.Collections.emptyList());

        when(weatherApiClient.getCurrentWeather(city)).thenReturn(Mono.just(mockWeatherResp));
        // Verify it dynamically requests 'tourism.sights' based on the 'Sunny' weather
        when(activityApiClient.getActivities(eq(city), eq("tourism.sights"))).thenReturn(Mono.just(mockActivityResp));

        // Act
        Mono<RecommendationResponse> resultMono = recommendationService.getRecommendationsForCity(city);

        // Assert using StepVerifier for Reactive Streams
        StepVerifier.create(resultMono)
                .expectNextMatches(response -> 
                        "Stockholm".equals(response.getCity()) && 
                        "Sunny".equals(response.getWeather().getDescription()))
                .verifyComplete();
    }
}
