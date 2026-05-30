package com.example.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class UrlRequestDto {
	@NotBlank(message = "Original URL is required")
	@Size(max = 5000)
	private String originalUrl;

	private String customAlias;

	private LocalDateTime expiresAt;
}
