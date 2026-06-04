package com.example.urlshortener.service.impl;

import com.example.urlshortener.dto.UrlRequestDto;
import com.example.urlshortener.dto.UrlResponseDto;
import com.example.urlshortener.entity.ClickAnalytics;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.exception.DuplicateShortCodeException;
import com.example.urlshortener.exception.ExpiredLinkException;
import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.repository.ClickAnalyticsRepository;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.service.UrlService;
import com.example.urlshortener.service.cache.CacheService;
import com.example.urlshortener.util.Base62Encoder;
import com.example.urlshortener.util.UserAgentUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UrlServiceImpl implements UrlService {

    private final ClickAnalyticsRepository clickAnalyticsRepository;
    private final CacheService cacheService;
    private final UrlMappingRepository urlMappingRepository;

    // ---------------------------
    // CREATE SHORT URL
    // ---------------------------
    @Override
    @Transactional
    public UrlResponseDto shortenUrl(UrlRequestDto requestDto) {

        // 1. Handle custom alias
        if (requestDto.getCustomAlias() != null
                && !requestDto.getCustomAlias().isBlank()) {

            if (urlMappingRepository.existsByShortCode(
                    requestDto.getCustomAlias())) {
                throw new DuplicateShortCodeException(
                        "Custom alias already exists: "
                        + requestDto.getCustomAlias());
            }

            // Save directly with custom alias — no temp needed
            UrlMapping urlMapping = UrlMapping.builder()
                    .originalUrl(requestDto.getOriginalUrl())
                    .shortCode(requestDto.getCustomAlias())
                    .expiresAt(requestDto.getExpiresAt())
                    .clickCount(0L)
                    .build();

            UrlMapping saved = urlMappingRepository.save(urlMapping);
            cacheService.saveUrl(saved.getShortCode(),
                    saved.getOriginalUrl());

            return buildResponse(saved);
        }

        // 2. Auto-generate: save with temp unique placeholder first
        //    (needed because short_code is NOT NULL in DB)
        String tempCode = "tmp_" + UUID.randomUUID()
                .toString().replace("-", "").substring(0, 8);

        UrlMapping urlMapping = UrlMapping.builder()
                .originalUrl(requestDto.getOriginalUrl())
                .shortCode(tempCode)          // ← temp placeholder
                .expiresAt(requestDto.getExpiresAt())
                .clickCount(0L)
                .build();

        UrlMapping saved = urlMappingRepository.save(urlMapping);

        // 3. Now we have the DB-generated ID → encode it to Base62
        String shortCode = Base62Encoder.encode(saved.getId());
        saved.setShortCode(shortCode);
        saved = urlMappingRepository.save(saved); // update with real code

        // 4. Cache in Redis
        cacheService.saveUrl(saved.getShortCode(), saved.getOriginalUrl());

        // 5. Build response
        return buildResponse(saved);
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
        String device  = UserAgentUtil.detectDevice(userAgent);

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
                .shortUrl("http://localhost:8085/r/"
                        + saved.getShortCode())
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

     // 2. Delete all click analytics for this URL first
     //    (because of foreign key constraint)
     clickAnalyticsRepository.deleteAll(
             clickAnalyticsRepository.findByUrlMapping(urlMapping));

     // 3. Delete from DB
     urlMappingRepository.delete(urlMapping);

     // 4. Remove from Redis cache
     cacheService.deleteUrl(shortCode);
 }
}