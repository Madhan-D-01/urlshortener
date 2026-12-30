package com.example.urlshortener.rate_limit;
import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RedisRateLimiterService
        implements RateLimiterService {

    private final StringRedisTemplate redisTemplate;

    private static final int LIMIT = 10;

    private static final Duration WINDOW =
            Duration.ofMinutes(1);

    private static final org.springframework.data.redis.core.script.RedisScript<Long> SCRIPT =
            new org.springframework.data.redis.core.script.DefaultRedisScript<>(
                    "local c = redis.call('INCR', KEYS[1]) "
                    + "if c == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]) end "
                    + "return c",
                    Long.class);

    @Override
    public boolean isAllowed(String key) {
        Long count = redisTemplate.execute(SCRIPT,
                java.util.List.of("rate_limit:" + key),
                String.valueOf(WINDOW.toSeconds()));
        return count != null && count <= LIMIT;
    }
}