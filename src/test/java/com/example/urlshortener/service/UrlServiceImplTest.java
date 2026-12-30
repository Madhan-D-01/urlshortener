package com.example.urlshortener.service;

import com.example.urlshortener.dto.UrlRequestDto;
import org.springframework.test.util.ReflectionTestUtils;
import com.example.urlshortener.dto.UrlResponseDto;
import com.example.urlshortener.entity.ClickAnalytics;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.exception.DuplicateShortCodeException;
import com.example.urlshortener.exception.ExpiredLinkException;
import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.repository.ClickAnalyticsRepository;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.service.cache.CacheService;
import com.example.urlshortener.service.impl.UrlServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UrlServiceImpl Tests")
class UrlServiceImplTest {

    @Mock
    private UrlMappingRepository urlMappingRepository;

    @Mock
    private CacheService cacheService;

    @Mock
    private ClickAnalyticsRepository clickAnalyticsRepository;

    @InjectMocks
    private UrlServiceImpl urlService;

    private UrlMapping sampleUrlMapping;
    private UrlRequestDto sampleRequest;

    // --------------------------------------------------
    // Setup — runs before EVERY test
    // --------------------------------------------------
    @BeforeEach
    void setUp() {

        // Set configurable backend URL for testing
        ReflectionTestUtils.setField(
                urlService,
                "baseUrl",
                "http://localhost:8085"
        );

        // A reusable sample UrlMapping entity
        sampleUrlMapping = UrlMapping.builder()
                .id(1L)
                .shortCode("1")
                .originalUrl("https://google.com")
                .clickCount(0L)
                .createdAt(LocalDateTime.now())
                .expiresAt(null)
                .build();

        // A reusable sample request DTO
        sampleRequest = new UrlRequestDto();
        sampleRequest.setOriginalUrl("https://google.com");
    }

    // ==================================================
    // SHORTEN URL TESTS
    // ==================================================

    @Test
    @DisplayName("Should shorten URL with a random 7-character code")
    void shouldShortenUrlSuccessfully() {
        when(urlMappingRepository.save(any(UrlMapping.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UrlResponseDto response = urlService.shortenUrl(sampleRequest);

        assertTrue(response.getShortCode().matches("[0-9a-zA-Z]{7}"));
        assertEquals("http://localhost:8085/r/" + response.getShortCode(),
                response.getShortUrl());
        verify(urlMappingRepository, times(1)).save(any(UrlMapping.class));
        verify(cacheService).saveUrl(response.getShortCode(), "https://google.com");
    }
    @Test
    @DisplayName("Should shorten URL with custom alias successfully")
    void shouldShortenUrlWithCustomAlias() {

        // ARRANGE
        sampleRequest.setCustomAlias("google");

        when(urlMappingRepository.existsByShortCode("google"))
                .thenReturn(false); // alias is available

        UrlMapping savedWithAlias = UrlMapping.builder()
                .id(2L)
                .shortCode("google")
                .originalUrl("https://google.com")
                .clickCount(0L)
                .createdAt(LocalDateTime.now())
                .build();

        when(urlMappingRepository.save(any(UrlMapping.class)))
                .thenReturn(savedWithAlias);

        // ACT
        UrlResponseDto response = urlService.shortenUrl(sampleRequest);

        // ASSERT
        assertEquals("google", response.getShortCode());
        assertEquals("http://localhost:8085/r/google", response.getShortUrl());

        // Only ONE save for custom alias (no temp needed)
        verify(urlMappingRepository, times(1)).save(any(UrlMapping.class));
    }

    @Test
    @DisplayName("Should throw DuplicateShortCodeException when custom alias exists")
    void shouldThrowExceptionForDuplicateAlias() {

        // ARRANGE
        sampleRequest.setCustomAlias("yt");

        when(urlMappingRepository.existsByShortCode("yt"))
                .thenReturn(true); // alias already taken

        // ACT + ASSERT
        assertThrows(DuplicateShortCodeException.class,
                () -> urlService.shortenUrl(sampleRequest));

        // Verify save was NEVER called
        verify(urlMappingRepository, never()).save(any(UrlMapping.class));
    }

    // ==================================================
    // GET ORIGINAL URL TESTS
    // ==================================================

    @Test
    @DisplayName("Should return UrlMapping for valid short code")
    void shouldReturnUrlMappingForValidCode() {

        // ARRANGE
        when(urlMappingRepository.findByShortCode("1"))
                .thenReturn(Optional.of(sampleUrlMapping));

        // ACT
        UrlMapping result = urlService.getOriginalUrl("1");

        // ASSERT
        assertNotNull(result);
        assertEquals("https://google.com", result.getOriginalUrl());
        assertEquals("1", result.getShortCode());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for unknown short code")
    void shouldThrowExceptionForUnknownCode() {

        // ARRANGE
        when(urlMappingRepository.findByShortCode("xyz"))
                .thenReturn(Optional.empty());

        // ACT + ASSERT
        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> urlService.getOriginalUrl("xyz"));

        assertTrue(ex.getMessage().contains("xyz"));
    }

    @Test
    @DisplayName("Should throw ExpiredLinkException for expired URL")
    void shouldThrowExceptionForExpiredUrl() {

        // ARRANGE — set expiry in the PAST
        sampleUrlMapping.setExpiresAt(
                LocalDateTime.now().minusDays(1));

        when(urlMappingRepository.findByShortCode("1"))
                .thenReturn(Optional.of(sampleUrlMapping));

        // ACT + ASSERT
        assertThrows(ExpiredLinkException.class,
                () -> urlService.getOriginalUrl("1"));
    }

    @Test
    @DisplayName("Should NOT throw exception for URL expiring in future")
    void shouldNotThrowForFutureExpiry() {

        // ARRANGE — set expiry in the FUTURE
        sampleUrlMapping.setExpiresAt(
                LocalDateTime.now().plusDays(7));

        when(urlMappingRepository.findByShortCode("1"))
                .thenReturn(Optional.of(sampleUrlMapping));

        // ACT + ASSERT — should NOT throw
        assertDoesNotThrow(() -> urlService.getOriginalUrl("1"));
    }

    // ==================================================
    // RESOLVE AND TRACK TESTS
    // ==================================================

    @Test
    @DisplayName("Should resolve URL and save click analytics")
    void shouldResolveAndTrackClick() {

        // ARRANGE
        when(urlMappingRepository.findByShortCode("1"))
                .thenReturn(Optional.of(sampleUrlMapping));
        when(cacheService.getUrl("1"))
                .thenReturn(null); // cache miss
        when(urlMappingRepository.save(any(UrlMapping.class)))
                .thenReturn(sampleUrlMapping);

        // ACT
        String result = urlService.resolveAndTrack("1",
                "Mozilla/5.0 Chrome/91.0");

        // ASSERT
        assertEquals("https://google.com", result);

        // Verify analytics was saved
        verify(clickAnalyticsRepository, times(1))
                .save(any(ClickAnalytics.class));

        // Verify click count was updated
        verify(urlMappingRepository, times(1))
                .save(any(UrlMapping.class));

        // Verify Redis was populated on cache miss
        verify(cacheService, times(1))
                .saveUrl(eq("1"), eq("https://google.com"));
    }

    @Test
    @DisplayName("Should throw ExpiredLinkException when resolving expired URL")
    void shouldThrowWhenResolvingExpiredUrl() {

        // ARRANGE
        sampleUrlMapping.setExpiresAt(
                LocalDateTime.now().minusHours(1));

        when(urlMappingRepository.findByShortCode("1"))
                .thenReturn(Optional.of(sampleUrlMapping));
        when(cacheService.getUrl("1")).thenReturn(null);

        // ACT + ASSERT
        assertThrows(ExpiredLinkException.class,
                () -> urlService.resolveAndTrack("1", "Chrome"));

        // Verify analytics was NEVER saved for expired URL
        verify(clickAnalyticsRepository, never())
                .save(any(ClickAnalytics.class));
    }

    // ==================================================
    // BASE62 ENCODER TESTS
    // ==================================================
}