package com.example.urlshortener.rate_limit;
import lombok.RequiredArgsConstructor;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisRateLimiterService
        implements RateLimiterService {

    private final StringRedisTemplate redisTemplate;

    private static final int LIMIT = 10;

    private static final Duration WINDOW =
            Duration.ofMinutes(1);

    @Override
    public boolean isAllowed(String key) {

        String redisKey =
                "rate_limit:" + key;

        Long count =
                redisTemplate.opsForValue()
                        .increment(redisKey);

        if (count == null) {
            return false;
        }

        if (count == 1) {

            redisTemplate.expire(
                    redisKey,
                    WINDOW
            );
        }

        return count <= LIMIT;
    }
}