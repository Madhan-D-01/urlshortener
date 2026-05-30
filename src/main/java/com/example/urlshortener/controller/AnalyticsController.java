package com.example.urlshortener.controller;

import com.example.urlshortener.dto.AnalyticsResponseDto;
import com.example.urlshortener.dto.TopUrlDto;
import com.example.urlshortener.service.AnalyticsService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/{shortCode}")
    public AnalyticsResponseDto analytics(
            @PathVariable String shortCode) {

        return analyticsService
                .getAnalytics(shortCode);
    }
    @GetMapping("/top")
    public Page<TopUrlDto> topUrls(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return analyticsService
                .getTopUrls(page, size);
    }
}