package com.example.urlshortener.rate_limit;

public interface RateLimiterService {

    boolean isAllowed(String key);
}