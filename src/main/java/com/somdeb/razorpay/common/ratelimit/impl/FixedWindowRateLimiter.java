package com.somdeb.razorpay.common.ratelimit.impl;

import com.somdeb.razorpay.common.ratelimit.RateLimitResult;
import com.somdeb.razorpay.common.ratelimit.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.rate-limit.method", havingValue = "fixed")
public class FixedWindowRateLimiter implements RateLimiter {
    private final StringRedisTemplate redisTemplate;
    @Override
    public RateLimitResult check(String key, int maxRequests, long timeWindowInSeconds) {
        String reisKey = "rate_limit:fixed:" + key;
        Long currentCount = redisTemplate.opsForValue().increment(reisKey);
        if(currentCount==null)
            return RateLimitResult.allowed(maxRequests);
        if (currentCount == 1) {
            redisTemplate.expire(reisKey, Duration.ofSeconds(timeWindowInSeconds));
        }
        if (currentCount > maxRequests) {
            Long ttl = redisTemplate.getExpire(reisKey, TimeUnit.SECONDS);
            int retryAfter = ttl != null && ttl > 0 ? ttl.intValue() : (int) timeWindowInSeconds;
            return RateLimitResult.denied(retryAfter);
        }
        return RateLimitResult.allowed(maxRequests - currentCount);
    }
}
