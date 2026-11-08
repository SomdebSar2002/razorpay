package com.somdeb.razorpay.common.ratelimit.impl;

import com.somdeb.razorpay.common.ratelimit.RateLimitResult;
import com.somdeb.razorpay.common.ratelimit.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.rate-limit.method", havingValue = "sliding-window")
public class SlidingWindowRateLimiter implements RateLimiter {
    private final StringRedisTemplate redisTemplate;
    private static final String SLIDING_WINDOW_LUA = """
            local key = KEYS[1]
            local now = tonumber(ARGV[1])
            local floor = tonumber(ARGV[2])
            local maxRequests = tonumber(ARGV[3])
            local ttl = tonumber(ARGV[4])
            local member = ARGV[5]
            
            --prune expired entries
            redis.call('ZREMRANGEBYSCORE', key, '-inf', floor)
            
            -- count current members
            local currentCount = redis.call('ZCARD', key)
            
            if count >= maxRequests then
                local oldest = redis.call('ZRANGE', key, 0, 0, 'WITHSCORES')
                local oldestScore = 0
                if #oldest > 0 then
                    oldestScore = tonumber(oldest[2])
                end
                return {0, 0, oldestScore}
            end
            -- add new member
            redis.call('ZADD', key, now, member)
            redis.call('EXPIRE', key, ttl)
            return {1, maxRequests - currentCount - 1, 0}
            end
            """;
    private final RedisScript<List<Long>> script = RedisScript.of(SLIDING_WINDOW_LUA, (Class<List<Long>>) (Class<?>)List.class);
    @Override
    public RateLimitResult check(String key, int maxRequests, long timeWindowInSeconds) {
        try{
            long now = System.currentTimeMillis();
            long floor = now - (timeWindowInSeconds * 1000);
            String member = UUID.randomUUID().toString();
            List<Long> result = redisTemplate.execute(script,
                    List.of(key),
                    String.valueOf(now),
                    String.valueOf(floor),
                    String.valueOf(maxRequests),
                    String.valueOf(timeWindowInSeconds+1),
                    member);
            if (result == null || result.isEmpty()) {

               return RateLimitResult.allowed(maxRequests); }
            boolean allowed = result.get(0) == 1;
            int remainingRequests = result.get(1).intValue();
            long oldsetScore = result.get(2);
           if(!allowed) {
                long retryAfter = oldsetScore>0?
                        Math.max(1,(oldsetScore+timeWindowInSeconds*1000-now)/1000)
                        :timeWindowInSeconds;
                return RateLimitResult.denied(retryAfter);
            }
            return RateLimitResult.allowed(remainingRequests);
        } catch (Exception e) {
            log.error("Error while checking rate limit for key {}: {}", key, e.getMessage(), e);
            return  RateLimitResult.allowed(maxRequests);
        }
    }
}
