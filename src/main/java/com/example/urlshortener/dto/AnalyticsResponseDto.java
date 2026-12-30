package com.example.urlshortener.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AnalyticsResponseDto {

    private String shortCode;

    private String originalUrl;

    private Long totalClicks;

    private Long chromeClicks;

    private Long firefoxClicks;

    private Long mobileClicks;

    private Long desktopClicks;
}