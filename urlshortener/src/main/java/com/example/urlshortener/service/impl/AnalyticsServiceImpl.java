package com.example.urlshortener.service.impl;

import org.springframework.stereotype.Service;

import com.example.urlshortener.dto.AnalyticsResponseDto;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.repository.ClickAnalyticsRepository;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.service.AnalyticsService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UrlMappingRepository urlMappingRepository;
    private final ClickAnalyticsRepository clickAnalyticsRepository;

    @Override
    public AnalyticsResponseDto getAnalytics(String shortCode) {


        UrlMapping urlMapping = urlMappingRepository
                .findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Short code not found: " + shortCode));
        String username = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();
        if (!username.equals(urlMapping.getOwnerUsername())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can only view analytics for your own links");
        }

        long totalClicks = clickAnalyticsRepository
                .countByUrlMapping(urlMapping);


        long chromeClicks = clickAnalyticsRepository
                .countByUrlMappingAndBrowser(urlMapping, "Chrome");
        long firefoxClicks = clickAnalyticsRepository
                .countByUrlMappingAndBrowser(urlMapping, "Firefox");


        long mobileClicks = clickAnalyticsRepository
                .countByUrlMappingAndDevice(urlMapping, "Mobile");
        long desktopClicks = clickAnalyticsRepository
                .countByUrlMappingAndDevice(urlMapping, "Desktop");


        return AnalyticsResponseDto.builder()
                .shortCode(shortCode)
                .originalUrl(urlMapping.getOriginalUrl())
                .totalClicks(totalClicks)
                .chromeClicks(chromeClicks)
                .firefoxClicks(firefoxClicks)
                .mobileClicks(mobileClicks)
                .desktopClicks(desktopClicks)
                .build();
    }
}