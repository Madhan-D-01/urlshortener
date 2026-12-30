package com.example.urlshortener.service.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor

public class CacheServiceImpl implements CacheService {

    private final StringRedisTemplate redisTemplate;

    private static final Duration URL_TTL =
            Duration.ofDays(7);

    @Override
    public void saveUrl(String shortCode,
                        String originalUrl) {

        redisTemplate.opsForValue()
                .set(shortCode,
                     originalUrl,
                     URL_TTL);
    }

    @Override
    public String getUrl(String shortCode) {

        return redisTemplate.opsForValue()
                .get(shortCode);
    }

    @Override
    public void deleteUrl(String shortCode) {

        redisTemplate.delete(shortCode);
    }
}
