package com.somdeb.razorpay.common.ratelimit;

public interface RateLimiter {
    RateLimitResult check(String key,int maxRequests, long timeWindowInSeconds);
}
