package com.reseassistent.client.dto;

import lombok.Data;

/**
 * STEG 2: Sekundär: Väder-API
 * Intern DTO för att mappa responsen från WeatherAPI.
 */
@Data
public class WeatherApiResponse {
    private Current current;

    @Data
    public static class Current {
        private double temp_c;
        private Condition condition;
    }

    @Data
    public static class Condition {
        private String text;
    }
}
