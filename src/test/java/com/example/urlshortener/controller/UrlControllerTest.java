package com.example.urlshortener.controller;

import com.example.urlshortener.config.SecurityConfig;
import com.example.urlshortener.dto.UrlRequestDto;
import com.example.urlshortener.dto.UrlResponseDto;
import com.example.urlshortener.exception.RateLimitExceededException;
import com.example.urlshortener.rate_limit.RateLimiterService;
import com.example.urlshortener.security.JwtAuthEntryPoint;
import com.example.urlshortener.security.JwtAuthFilter;
import com.example.urlshortener.security.JwtService;
import com.example.urlshortener.service.UrlService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UrlController.class)
@Import({SecurityConfig.class,
        JwtAuthFilter.class,
        JwtAuthEntryPoint.class})
@DisplayName("UrlController Tests")
class UrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UrlService urlService;

    @MockBean
    private RateLimiterService rateLimiterService;

    @MockBean
    private JwtService jwtService;

    // --------------------------------------------------
    // POST /api/v1/urls/shorten
    // --------------------------------------------------

    @Test
    @DisplayName("Should return 201 when URL shortened successfully")
    void shouldReturn201WhenUrlShortened() throws Exception {

        // ARRANGE
        UrlRequestDto request = new UrlRequestDto();
        request.setOriginalUrl("https://google.com");

        UrlResponseDto response = UrlResponseDto.builder()
                .originalUrl("https://google.com")
                .shortCode("1")
                .shortUrl("http://localhost:8085/r/1")
                .createdAt(LocalDateTime.now())
                .build();

        when(rateLimiterService.isAllowed(anyString()))
                .thenReturn(true); // allow the request
        when(urlService.shortenUrl(any(UrlRequestDto.class)))
                .thenReturn(response);

        // ACT + ASSERT
        mockMvc.perform(post("/api/v1/urls/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").value("1"))
                .andExpect(jsonPath("$.originalUrl")
                        .value("https://google.com"))
                .andExpect(jsonPath("$.shortUrl")
                        .value("http://localhost:8085/r/1"));
    }

    @Test
    @DisplayName("Should return 429 when rate limit exceeded")
    void shouldReturn429WhenRateLimitExceeded() throws Exception {

        // ARRANGE
        UrlRequestDto request = new UrlRequestDto();
        request.setOriginalUrl("https://google.com");

        when(rateLimiterService.isAllowed(anyString()))
                .thenReturn(false); // block the request

        // ACT + ASSERT
        mockMvc.perform(post("/api/v1/urls/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message")
                        .value("Rate limit exceeded. Try again later."));
    }

    @Test
    @DisplayName("Should return 400 when originalUrl is blank")
    void shouldReturn400WhenUrlIsBlank() throws Exception {

        // ARRANGE — empty URL (fails @NotBlank validation)
        UrlRequestDto request = new UrlRequestDto();
        request.setOriginalUrl("");

        when(rateLimiterService.isAllowed(anyString()))
                .thenReturn(true);

        // ACT + ASSERT
        mockMvc.perform(post("/api/v1/urls/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when request body is missing")
    void shouldReturn400WhenBodyIsMissing() throws Exception {

        // ACT + ASSERT — no body sent
        mockMvc.perform(post("/api/v1/urls/shorten")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}