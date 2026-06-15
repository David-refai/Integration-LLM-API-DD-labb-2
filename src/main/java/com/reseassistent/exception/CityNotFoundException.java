package com.reseassistent.exception;

/**
 * Thrown when the Geocoding API cannot resolve the given city name to coordinates.
 */
public class CityNotFoundException extends RuntimeException {

    private final String city;

    public CityNotFoundException(String city) {
        super("Geocoding failed: Could not find city '" + city + "'");
        this.city = city;
    }

    public String getCity() {
        return city;
    }
}
