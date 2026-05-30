package com.example.urlshortener.service;

import com.example.urlshortener.dto.AnalyticsResponseDto;
import com.example.urlshortener.dto.TopUrlDto;
import org.springframework.data.domain.Page;

public interface AnalyticsService {

    AnalyticsResponseDto getAnalytics(
            String shortCode);

    Page<TopUrlDto> getTopUrls(
            int page,
            int size);
}