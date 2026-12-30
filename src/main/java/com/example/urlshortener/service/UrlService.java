package com.example.urlshortener.service;

import com.example.urlshortener.dto.UrlRequestDto;
import com.example.urlshortener.dto.UrlResponseDto;
import com.example.urlshortener.entity.UrlMapping;

public interface UrlService {

	UrlResponseDto shortenUrl(UrlRequestDto requestDto);

	UrlMapping getOriginalUrl(String shortCode);

	void deleteUrl(String shortCode);

	String resolveAndTrack(String shortCode, String userAgent);
}