package com.example.urlshortener.controller;

import com.example.urlshortener.dto.UrlRequestDto;
import com.example.urlshortener.dto.UrlResponseDto;
import com.example.urlshortener.exception.RateLimitExceededException;
import com.example.urlshortener.rate_limit.RateLimiterService;
import com.example.urlshortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/urls")
@RequiredArgsConstructor
public class UrlController {

    private final RateLimiterService rateLimiterService;
    private final UrlService urlService;

    // ---------------------------
    // POST /api/v1/urls/shorten
    // ---------------------------
    @PostMapping("/shorten")
    public ResponseEntity<UrlResponseDto> shortenUrl(
            @Valid @RequestBody UrlRequestDto requestDto,
            HttpServletRequest request) {

        String clientIp = request.getRemoteAddr();
        boolean allowed = rateLimiterService.isAllowed(clientIp);

        if (!allowed) {
            throw new RateLimitExceededException(
                    "Rate limit exceeded. Try again later.");
        }

        UrlResponseDto response = urlService.shortenUrl(requestDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ---------------------------
    // DELETE /api/v1/urls/{shortCode}
    // ---------------------------
    @DeleteMapping("/{shortCode}")
    public ResponseEntity<Map<String, String>> deleteUrl(
            @PathVariable String shortCode) {

        urlService.deleteUrl(shortCode);

        return ResponseEntity
                .ok(Map.of(
                        "message", "Short URL deleted successfully",
                        "shortCode", shortCode
                ));
    }
}