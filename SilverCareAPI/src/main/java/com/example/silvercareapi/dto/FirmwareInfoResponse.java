package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class FirmwareInfoResponse {
    private String currentVersion;
    private String latestVersion;
    private String updateSize;
    private String releaseDate;
    private String description;
    private boolean updateAvailable;
}
