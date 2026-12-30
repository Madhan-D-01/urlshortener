package com.example.urlshortener.service.cache;

public interface CacheService {

    void saveUrl(String shortCode,
                 String originalUrl);

    String getUrl(String shortCode);

    void deleteUrl(String shortCode);
}