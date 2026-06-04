package com.example.urlshortener;

import com.example.urlshortener.rate_limit.RateLimiterService;
import com.example.urlshortener.service.cache.CacheService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.mockito.Mockito.mock;

@TestConfiguration
public class TestCacheConfig {

	// Provide a mock RedisConnectionFactory
	// so StringRedisTemplate bean can be created
	@Bean
	@Primary
	public RedisConnectionFactory redisConnectionFactory() {
		return mock(RedisConnectionFactory.class);
	}

	// Provide a mock StringRedisTemplate
	// so CacheServiceImpl and RedisRateLimiterService don't crash
	@Bean
	@Primary
	public StringRedisTemplate stringRedisTemplate() {
		return mock(StringRedisTemplate.class);
	}

	// Override CacheService with in-memory HashMap
	@Bean
	@Primary
	public CacheService cacheService() {
		return new CacheService() {
			private final java.util.Map<String, String> cache = new java.util.HashMap<>();

			@Override
			public void saveUrl(String shortCode, String originalUrl) {
				cache.put(shortCode, originalUrl);
			}

			@Override
			public String getUrl(String shortCode) {
				return cache.get(shortCode);
			}

			@Override
			public void deleteUrl(String shortCode) {
				cache.remove(shortCode);
			}
		};
	}

	// Override RateLimiter — always allow in tests
	@Bean
	@Primary
	public RateLimiterService rateLimiterService() {
		return key -> true;
	}
}