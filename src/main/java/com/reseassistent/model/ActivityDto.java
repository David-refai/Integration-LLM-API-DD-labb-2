package com.reseassistent.model;

import lombok.Builder;
import lombok.Data;

/**
 * STEG 1: Data Transfer
 * DTO som representerar en intressepunkt/aktivitet för klienten.
 */
@Data
@Builder
public class ActivityDto {
    private String name;
    private String type;
    private String address;
}
