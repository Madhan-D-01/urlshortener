package com.example.urlshortener.service;

import com.example.urlshortener.dto.AnalyticsResponseDto;

public interface AnalyticsService {

    AnalyticsResponseDto getAnalytics(
            String shortCode);
}