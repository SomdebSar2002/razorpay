package com.somdeb.razorpay.common.ratelimit.impl;

import com.somdeb.razorpay.common.ratelimit.RateLimitResult;
import com.somdeb.razorpay.common.ratelimit.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.rate-limit.method", havingValue = "token-bucket")
public class TokenBucketRateLimiter implements RateLimiter {

    private static final RedisScript<List> SCRIPT = new DefaultRedisScript<>("""
            local key = KEYS[1]
            local capacity = tonumber(ARGV[1])
            local refillRateSec = tonumber(ARGV[2])
            local nowMs = tonumber(ARGV[3])   
            local ttlSeconds = tonumber(ARGV[4])
            local data = redis.call('HMGET', key, 'tokens', 'ts')
            local tokens = tonumber(data[1])
            local lastRefillTs = tonumber(data[2])
            if tokens == nil then
                tokens = capacity
                lastRefillTs = nowMs
            end
            
            local elapsedMs = Math.max(0, nowMs - lastRefillTs)
            tokens = Math.min(capacity, tokens + (elapsedMs / 1000) * refillRateSec)
            
            local allowed = 0
            if tokens >= 1 then
                allowed = 1
                tokens = tokens - 1
            end
            
            redis.call('HMSET', key, 'tokens', tokens, 'ts', nowMs)
            redis.call('EXPIRE', key, ttlSeconds)
            
            local retryAfter = 0
            if allowed == 0 then
                retryAfter = math.ceil((1 - tokens) / refillRateSec)
            end
            return {allowed, Math.floor(tokens), retryAfter}
                    """, List.class);
    private final StringRedisTemplate redisTemplate;

    @Override
    public RateLimitResult check(String key, int maxRequests, long timeWindowInSeconds) {
        try{
            String redisKey = "ratelimit:bucket:" + key;
            long now = System.currentTimeMillis();
            double refillRate = (double) maxRequests / timeWindowInSeconds;
            long ttl = timeWindowInSeconds * 2; // Set TTL to twice the time window to ensure the key persists long enough
            List<Long> result = redisTemplate.execute(SCRIPT, List.of(redisKey),
                    String.valueOf(maxRequests),
                    String.valueOf(refillRate),
                    String.valueOf(now),
                    String.valueOf(ttl));
            boolean allowed = result.get(0) == 1;
            long remainingRequests = result.get(1);
            long retryAfterSeconds = result.get(2);
            return allowed ? RateLimitResult.allowed(remainingRequests) : RateLimitResult.denied(retryAfterSeconds);
        }
        catch (Exception e) {
            log.error("Error occurred while checking rate limit for key: {}", key, e);
            return RateLimitResult.allowed(maxRequests);
        }
    }
}
