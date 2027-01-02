package com.example.urlshortener.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UrlSafetyService {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private final ObjectMapper objectMapper;
    private final String apiKey;

    public UrlSafetyService(ObjectMapper objectMapper,
            @Value("${SAFE_BROWSING_API_KEY:}") String apiKey) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
    }

    public boolean isUnsafe(String url) {
        if (apiKey.isBlank()) {
            return false;
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(
                    "https://safebrowsing.googleapis.com/v5/urls:search?alt=json&urls="
                            + URLEncoder.encode(url, StandardCharsets.UTF_8)))
                    .header("x-goog-api-key", apiKey)
                    .timeout(Duration.ofSeconds(3))
                    .build();
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Safe Browsing returned status {}", response.statusCode());
                return false;
            }
            return !objectMapper.readTree(response.body()).path("threats").isEmpty();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            log.warn("Safe Browsing check failed: {}", e.getClass().getSimpleName());
            return false;
        }
    }
}