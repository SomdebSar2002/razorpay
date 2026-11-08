package com.somdeb.razorpay.common.ratelimit.impl;

import com.somdeb.razorpay.common.ratelimit.RateLimitResult;
import com.somdeb.razorpay.common.ratelimit.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.rate-limit.method", havingValue = "fixed")
public class FixedWindowRateLimiter implements RateLimiter {

    private static final RedisScript<List> SCRIPT = new DefaultRedisScript<>("""
            local key = KEYS[1]
            local maxRequests = tonumber(ARGV[1])
            local timeWindowInSeconds = tonumber(ARGV[2])
            local currentCount = redis.call('INCR', key)
            if currentCount == 1 then
                redis.call('EXPIRE', key, timeWindowInSeconds)
            end
            if currentCount > maxRequests then
                local ttl = redis.call('TTL', key)
                return {0, ttl}
            else
                return {1, maxRequests - currentCount}
            end
            """, List.class);
    private final StringRedisTemplate redisTemplate;
    @Override
    public RateLimitResult check(String key, int maxRequests, long timeWindowInSeconds) {
        try {
            String reisKey = "rate_limit:fixed:" + key;
            List<Long> result = redisTemplate.execute(SCRIPT,
                    List.of(reisKey),
                    String.valueOf(maxRequests),
                    String.valueOf(timeWindowInSeconds));
            boolean allowed = result.get(0) == 1;
            if(!allowed) {
                long retryAfter = result.get(1);
                return RateLimitResult.denied(retryAfter);
            }
            int remainingRequests = result.get(1).intValue();
            return RateLimitResult.allowed(remainingRequests);
        } catch (DataAccessException e) {
            log.warn("Redis access error during rate limiting: {}", e.getMessage());
            return RateLimitResult.allowed(maxRequests);
        }
    }
}
