package com.reseassistent.model;

import lombok.Builder;
import lombok.Data;
import java.util.List;

/**
 * STEG 1: Data Transfer
 * DTO för huvudsvaret till klienten. Denna klass frikopplar vår applikation
 * från hur de externa API:erna strukturerar sin data.
 */
@Data
@Builder
public class RecommendationResponse {
    private String city;
    private WeatherDto weather;
    private List<ActivityDto> activities;
}
