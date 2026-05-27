package com.reseassistent.model;

import lombok.Builder;
import lombok.Data;

/**
 * STEG 1: Data Transfer
 * DTO som representerar väderinformation för klienten.
 */
@Data
@Builder
public class WeatherDto {
    private String description;
    private double temperature;
}
