package com.somdeb.razorpay.merchant.cache.impl;

import com.somdeb.razorpay.merchant.cache.ApiCacheEntry;
import com.somdeb.razorpay.merchant.cache.ApiKeyCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class RedisApiKeyCache implements ApiKeyCache {

    private final StringRedisTemplate redisTemplate;
    private static final String CACHE_PREFIX = "api_key_cache:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);
    private final ObjectMapper objectMapper;


    @Override
    public Optional<ApiCacheEntry> get(String keyId) {
       try{
           String json = redisTemplate.opsForValue().get(CACHE_PREFIX+keyId);
              if (json == null) {
                  return Optional.empty();
              }
              return Optional.of(objectMapper.readValue(json, ApiCacheEntry.class));

       } catch (Exception e) {
           log.warn("Error while fetching API key from Redis cache for keyId {}: {}", keyId, e.getMessage());
              return Optional.empty();
       }
    }

    @Override
    public void put(String keyId, ApiCacheEntry entry) {
            try{
                redisTemplate.opsForValue().set(CACHE_PREFIX + keyId, objectMapper.writeValueAsString(entry), CACHE_TTL);
            } catch (Exception e) {
                log.warn("Error while putting API key into Redis cache for keyId {}: {}", keyId, e.getMessage());
            }
    }

    @Override
    public void evict(String keyId) {
        redisTemplate.delete(CACHE_PREFIX + keyId);
    }
}
