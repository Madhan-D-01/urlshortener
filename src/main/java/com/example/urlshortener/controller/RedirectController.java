package com.example.urlshortener.controller;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.service.UrlService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class RedirectController {

    private final UrlService urlService;

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode) {

        UrlMapping urlMapping =
                urlService.getOriginalUrl(shortCode);

        return ResponseEntity
                .status(302)
                .header(
                        HttpHeaders.LOCATION,
                        urlMapping.getOriginalUrl()
                )
                .build();
    }
}