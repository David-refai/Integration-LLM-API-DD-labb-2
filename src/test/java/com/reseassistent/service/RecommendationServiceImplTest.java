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

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link RecommendationServiceImpl}.
 * Uses real DTO instances instead of mocking Lombok @Data classes
 * to avoid Mockito inline-mock issues on Java 21+.
 */
@ExtendWith(MockitoExtension.class)
class RecommendationServiceImplTest {

    @Mock
    private WeatherApiClient weatherApiClient;

    @Mock
    private ActivityApiClient activityApiClient;

    @InjectMocks
    private RecommendationServiceImpl recommendationService;

    /**
     * Helper: build a real WeatherApiResponse with the given condition text and temperature.
     */
    private WeatherApiResponse buildWeatherResponse(String conditionText, double tempC) {
        WeatherApiResponse response = new WeatherApiResponse();
        WeatherApiResponse.Current current = new WeatherApiResponse.Current();
        WeatherApiResponse.Condition condition = new WeatherApiResponse.Condition();
        condition.setText(conditionText);
        current.setCondition(condition);
        current.setTemp_c(tempC);
        response.setCurrent(current);
        return response;
    }

    /**
     * Helper: build a real ActivityApiResponse with the given features.
     */
    private ActivityApiResponse buildActivityResponse(List<ActivityApiResponse.Feature> features) {
        ActivityApiResponse response = new ActivityApiResponse();
        response.setFeatures(features);
        return response;
    }

    /**
     * Helper: create a single Feature with name, address, and categories.
     */
    private ActivityApiResponse.Feature buildFeature(String name, String address, List<String> categories) {
        ActivityApiResponse.Feature feature = new ActivityApiResponse.Feature();
        ActivityApiResponse.Properties props = new ActivityApiResponse.Properties();
        props.setName(name);
        props.setFormatted(address);
        props.setCategories(categories);
        feature.setProperties(props);
        return feature;
    }

    @Test
    void getRecommendationsForCity_SunnyWeather_ShouldReturnSights() {
        // Arrange
        String city = "Stockholm";

        WeatherApiResponse weatherResp = buildWeatherResponse("Sunny", 22.0);
        ActivityApiResponse activityResp = buildActivityResponse(List.of(
                buildFeature("Vasa Museum", "Galärvarvsvägen 14", List.of("tourism.sights"))
        ));

        when(weatherApiClient.getCurrentWeather(city)).thenReturn(Mono.just(weatherResp));
        when(activityApiClient.getActivities(eq(city), eq("tourism.sights"))).thenReturn(Mono.just(activityResp));

        // Act & Assert
        StepVerifier.create(recommendationService.getRecommendationsForCity(city))
                .assertNext(response -> {
                    assertEquals("Stockholm", response.getCity());
                    assertEquals("Sunny", response.getWeather().getDescription());
                    assertEquals(22.0, response.getWeather().getTemperature());
                    assertEquals(1, response.getActivities().size());
                    assertEquals("Vasa Museum", response.getActivities().get(0).getName());
                })
                .verifyComplete();
    }

    @Test
    void getRecommendationsForCity_RainyWeather_ShouldReturnMuseums() {
        // Arrange
        String city = "Gothenburg";

        WeatherApiResponse weatherResp = buildWeatherResponse("Light rain", 12.0);
        ActivityApiResponse activityResp = buildActivityResponse(List.of(
                buildFeature("City Museum", "Norra Hamngatan 12", List.of("entertainment.museum"))
        ));

        when(weatherApiClient.getCurrentWeather(city)).thenReturn(Mono.just(weatherResp));
        when(activityApiClient.getActivities(eq(city), eq("entertainment.museum"))).thenReturn(Mono.just(activityResp));

        // Act & Assert
        StepVerifier.create(recommendationService.getRecommendationsForCity(city))
                .assertNext(response -> {
                    assertEquals("Gothenburg", response.getCity());
                    assertEquals("Light rain", response.getWeather().getDescription());
                    assertEquals(12.0, response.getWeather().getTemperature());
                    assertEquals(1, response.getActivities().size());
                    assertEquals("City Museum", response.getActivities().get(0).getName());
                })
                .verifyComplete();
    }

    @Test
    void getRecommendationsForCity_EmptyActivities_ShouldReturnEmptyList() {
        // Arrange
        String city = "Malmö";

        WeatherApiResponse weatherResp = buildWeatherResponse("Cloudy", 15.0);
        ActivityApiResponse activityResp = buildActivityResponse(Collections.emptyList());

        when(weatherApiClient.getCurrentWeather(city)).thenReturn(Mono.just(weatherResp));
        when(activityApiClient.getActivities(eq(city), eq("tourism.sights"))).thenReturn(Mono.just(activityResp));

        // Act & Assert
        StepVerifier.create(recommendationService.getRecommendationsForCity(city))
                .assertNext(response -> {
                    assertEquals("Malmö", response.getCity());
                    assertNotNull(response.getWeather());
                    assertTrue(response.getActivities().isEmpty());
                })
                .verifyComplete();
    }

    @Test
    void getRecommendationsForCity_NullFeatures_ShouldReturnEmptyList() {
        // Arrange
        String city = "Uppsala";

        WeatherApiResponse weatherResp = buildWeatherResponse("Sunny", 25.0);
        ActivityApiResponse activityResp = new ActivityApiResponse(); // features is null

        when(weatherApiClient.getCurrentWeather(city)).thenReturn(Mono.just(weatherResp));
        when(activityApiClient.getActivities(eq(city), eq("tourism.sights"))).thenReturn(Mono.just(activityResp));

        // Act & Assert
        StepVerifier.create(recommendationService.getRecommendationsForCity(city))
                .assertNext(response -> {
                    assertEquals("Uppsala", response.getCity());
                    assertTrue(response.getActivities().isEmpty());
                })
                .verifyComplete();
    }
}
