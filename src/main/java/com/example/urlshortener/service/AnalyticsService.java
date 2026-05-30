package com.example.urlshortener.service;
import com.example.urlshortener.dto.AnalyticsResponseDto;
import com.example.urlshortener.dto.TopUrlDto;
import com.example.urlshortener.repository.UrlMappingRepository;

import org.springdoc.core.converters.models.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface AnalyticsService {

    AnalyticsResponseDto getAnalytics(
            String shortCode);

  
@Override
public Page<TopUrlDto> getTopUrls(
        int page,
        int size) {

    Pageable pageable =
            PageRequest.of(page, size);

    return UrlMappingRepository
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