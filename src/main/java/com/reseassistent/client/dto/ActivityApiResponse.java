package com.reseassistent.client.dto;

import lombok.Data;
import java.util.List;

/**
 * STEG 3: Primär: Aktivitets-API
 * Intern DTO för att mappa responsen från Geoapify (Places API).
 */
@Data
public class ActivityApiResponse {
    private List<Feature> features;

    @Data
    public static class Feature {
        private Properties properties;
    }

    @Data
    public static class Properties {
        private String name;
        private String formatted; // Adress
        private List<String> categories;
    }
}
