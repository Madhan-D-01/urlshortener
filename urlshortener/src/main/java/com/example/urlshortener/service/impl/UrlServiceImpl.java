package com.example.urlshortener.service.impl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.urlshortener.dto.UrlRequestDto;
import com.example.urlshortener.dto.UrlResponseDto;
import com.example.urlshortener.entity.ClickAnalytics;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.exception.DuplicateShortCodeException;
import com.example.urlshortener.exception.ExpiredLinkException;
import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.repository.ClickAnalyticsRepository;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.service.UrlSafetyService;
import com.example.urlshortener.service.UrlService;
import com.example.urlshortener.service.cache.CacheService;
import com.example.urlshortener.util.ShortCodeGenerator;
import com.example.urlshortener.util.UserAgentUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UrlServiceImpl implements UrlService {

    private final ClickAnalyticsRepository clickAnalyticsRepository;
    private final CacheService cacheService;
    private final UrlSafetyService urlSafetyService;
    private final UrlMappingRepository urlMappingRepository;
    @Value("${app.base-url:http://localhost:8085}")
    private String baseUrl;

    // ---------------------------
    // CREATE SHORT URL
    // ---------------------------
    @Override
    @Transactional
    public UrlResponseDto shortenUrl(UrlRequestDto requestDto) {
        if (urlSafetyService.isUnsafe(requestDto.getOriginalUrl())) {
            throw new IllegalArgumentException(
                    "Google Safe Browsing flags this address as unsafe");
        }
        String alias = requestDto.getCustomAlias();
        String shortCode;

        if (alias != null && !alias.isBlank()) {
            if (urlMappingRepository.existsByShortCode(alias)) {
                throw new DuplicateShortCodeException(
                        "Custom alias already exists: " + alias);
            }
            shortCode = alias;
        } else {
            shortCode = generateUniqueCode();
        }

        UrlMapping saved = urlMappingRepository.save(UrlMapping.builder()
                .originalUrl(requestDto.getOriginalUrl())
                .shortCode(shortCode)
                .ownerUsername(currentUsername())
                .expiresAt(requestDto.getExpiresAt())
                .build());

        cacheService.saveUrl(saved.getShortCode(), saved.getOriginalUrl());
        return buildResponse(saved);
    }

    private String generateUniqueCode() {
        for (int attempt = 0; attempt < 5; attempt++) {
            String code = ShortCodeGenerator.generate();
            if (!urlMappingRepository.existsByShortCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Could not generate a unique short code");
    }

    // ---------------------------
    // RESOLVE + TRACK CLICK
    // ---------------------------
    @Override
    @Transactional
    public String resolveAndTrack(String shortCode, String userAgent) {

        // 1. Always load from DB for expiry + click count correctness
        UrlMapping urlMapping = urlMappingRepository
                .findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Short URL not found: " + shortCode));
        if (urlMapping.isDisabled()) {
            throw new ExpiredLinkException("This link has been disabled");
        }
        // 2. Populate cache if miss
        if (cacheService.getUrl(shortCode) == null) {
            cacheService.saveUrl(shortCode, urlMapping.getOriginalUrl());
        }

        // 3. Expiry check
        if (urlMapping.getExpiresAt() != null
                && urlMapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ExpiredLinkException("Short URL has expired");
        }

        // 4. Parse User-Agent
        String browser = UserAgentUtil.detectBrowser(userAgent);
        String device = UserAgentUtil.detectDevice(userAgent);

        // 5. Save click analytics
        ClickAnalytics analytics = ClickAnalytics.builder()
                .urlMapping(urlMapping)
                .browser(browser)
                .device(device)
                .build();
        clickAnalyticsRepository.save(analytics);

        // 6. Increment click count
        urlMapping.setClickCount(
                (urlMapping.getClickCount() == null
                ? 0 : urlMapping.getClickCount()) + 1);
        urlMappingRepository.save(urlMapping);

        return urlMapping.getOriginalUrl();
    }

    // ---------------------------
    // GET ORIGINAL URL
    // ---------------------------
    @Override
    public UrlMapping getOriginalUrl(String shortCode) {

        UrlMapping urlMapping = urlMappingRepository
                .findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Short URL not found: " + shortCode));

        if (urlMapping.getExpiresAt() != null
                && urlMapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ExpiredLinkException("Short URL has expired");
        }

        return urlMapping;
    }

    // ---------------------------
    // HELPER
    // ---------------------------
    private UrlResponseDto buildResponse(UrlMapping saved) {
        return UrlResponseDto.builder()
                .originalUrl(saved.getOriginalUrl())
                .shortCode(saved.getShortCode())
                .shortUrl(baseUrl + "/r/" + saved.getShortCode())
                .createdAt(saved.getCreatedAt())
                .expiresAt(saved.getExpiresAt())
                .build();
    }
    // ---------------------------
    // DELETE SHORT URL
    // ---------------------------

    @Override
    @Transactional
    public void deleteUrl(String shortCode) {

        // 1. Find the URL or throw 404
        UrlMapping urlMapping = urlMappingRepository
                .findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Short URL not found: " + shortCode));
        String username = currentUsername();
        if (username == null || !username.equals(urlMapping.getOwnerUsername())) {
            throw new AccessDeniedException("You can only delete your own links");
        }

        // 2. Delete all click analytics for this URL first
        //    (because of foreign key constraint)
        clickAnalyticsRepository.deleteAll(
                clickAnalyticsRepository.findByUrlMapping(urlMapping));

        // 3. Delete from DB
        urlMappingRepository.delete(urlMapping);

        // 4. Remove from Redis cache
        cacheService.deleteUrl(shortCode);
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return auth.getName();
    }
}
