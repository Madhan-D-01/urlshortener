package com.example.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class UrlRequestDto {

    @NotBlank(message = "Original URL is required")
    @Size(max = 5000, message = "URL is too long")
    @Pattern(regexp = "^https?://.+", message = "URL must start with http:// or https://")
    private String originalUrl;

    @Pattern(regexp = "^[A-Za-z0-9_-]{3,20}$",
             message = "Alias must be 3-20 letters, numbers, - or _")
    private String customAlias;

    private LocalDateTime expiresAt;
}