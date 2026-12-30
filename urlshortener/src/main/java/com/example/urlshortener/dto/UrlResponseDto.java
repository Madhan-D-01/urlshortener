package com.example.urlshortener.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UrlResponseDto {
	   private String originalUrl;

	    private String shortCode;

	    private String shortUrl;

	    private LocalDateTime createdAt;

	    private LocalDateTime expiresAt;
}
