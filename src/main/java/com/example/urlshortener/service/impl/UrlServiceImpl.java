package com.example.urlshortener.service.impl;

import com.example.urlshortener.dto.UrlRequestDto;

import com.example.urlshortener.dto.UrlResponseDto;
import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.exception.DuplicateShortCodeException;
import com.example.urlshortener.exception.ExpiredLinkException;
import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.service.UrlService;
import com.example.urlshortener.service.cache.CacheService;
import com.example.urlshortener.util.Base62Encoder;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UrlServiceImpl implements UrlService {
	private final CacheService cacheService;

    private final UrlMappingRepository urlMappingRepository;

    @Override
    public UrlResponseDto shortenUrl(UrlRequestDto requestDto) {

        String shortCode;

        
        if (requestDto.getCustomAlias() != null
                && !requestDto.getCustomAlias().isBlank()) {

            if (urlMappingRepository.existsByShortCode(
                    requestDto.getCustomAlias())) {

                throw new DuplicateShortCodeException(
                        "Custom alias already exists"
                );
            }

            shortCode = requestDto.getCustomAlias();

        } else {

            
            shortCode = generateTemporaryCode();
        }

        UrlMapping urlMapping = UrlMapping.builder()
                .originalUrl(requestDto.getOriginalUrl())
                .shortCode(shortCode)
                .expiresAt(requestDto.getExpiresAt())
                .build();

        UrlMapping saved = urlMappingRepository.save(urlMapping);

      
        if (requestDto.getCustomAlias() == null
                || requestDto.getCustomAlias().isBlank()) {

            shortCode = Base62Encoder.encode(saved.getId());

            saved.setShortCode(shortCode);

            saved = urlMappingRepository.save(saved);
        }

        return UrlResponseDto.builder()
                .originalUrl(saved.getOriginalUrl())
                .shortCode(saved.getShortCode())
                .shortUrl("http://localhost:8080/" + saved.getShortCode())
                .createdAt(saved.getCreatedAt())
                .expiresAt(saved.getExpiresAt())
                .build();
    }

    private String generateTemporaryCode() {
        return "temp";
    }
    @Override
    public UrlMapping getOriginalUrl(String shortCode) {

        UrlMapping urlMapping =
                urlMappingRepository.findByShortCode(shortCode)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Short URL has expired"
                                		));

        if (urlMapping.getExpiresAt() != null &&
                urlMapping.getExpiresAt().isBefore(LocalDateTime.now())) {

        	throw new ResourceNotFoundException(
        	        "Short URL has expired"
        	);
        }

        urlMapping.setClickCount(
                urlMapping.getClickCount() + 1
        );

        urlMappingRepository.save(urlMapping);

        return urlMapping;
    }
}