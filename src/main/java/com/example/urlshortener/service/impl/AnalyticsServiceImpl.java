package com.example.urlshortener.service.impl;

import org.springframework.stereotype.Service;

import com.example.urlshortener.dto.AnalyticsResponseDto;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.repository.ClickAnalyticsRepository;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.service.AnalyticsService;

import lombok.RequiredArgsConstructor;
import com.example.urlshortener.dto.TopUrlDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl
        implements AnalyticsService {

    private final UrlMappingRepository
            urlMappingRepository;

    private final ClickAnalyticsRepository
            clickAnalyticsRepository;
    @Override
    public Page<TopUrlDto> getTopUrls(
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        return urlMappingRepository
                .findAllByOrderByClickCountDesc(
                        pageable
                )
                .map(url ->
                        new TopUrlDto(
                                url.getShortCode(),
                                url.getClickCount()
                        )
                );
    }

    @Override
    public AnalyticsResponseDto getAnalytics(
            String shortCode) {

        UrlMapping urlMapping =
                urlMappingRepository
                        .findByShortCode(shortCode)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "URL not found"
                                ));

        return AnalyticsResponseDto.builder()
                .shortCode(shortCode)
                .originalUrl(
                        urlMapping.getOriginalUrl()
                )
                .totalClicks(
                        clickAnalyticsRepository
                                .countByUrlMapping(
                                        urlMapping
                                )
                )
                .chromeClicks(
                        clickAnalyticsRepository
                                .countByUrlMappingAndBrowser(
                                        urlMapping,
                                        "Chrome"
                                )
                )
                .firefoxClicks(
                        clickAnalyticsRepository
                                .countByUrlMappingAndBrowser(
                                        urlMapping,
                                        "Firefox"
                                )
                )
                .mobileClicks(
                        clickAnalyticsRepository
                                .countByUrlMappingAndDevice(
                                        urlMapping,
                                        "Mobile"
                                )
                )
                .desktopClicks(
                        clickAnalyticsRepository
                                .countByUrlMappingAndDevice(
                                        urlMapping,
                                        "Desktop"
                                )
                )
                .build();
    }
}