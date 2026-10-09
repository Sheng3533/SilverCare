package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class SafeZoneRequest {
    private Long elderUserId;
    private String name;
    private Double latitude;
    private Double longitude;
    private Integer radiusMeters;
    private String address;
    private Boolean enabled;
}
