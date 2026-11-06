package com.somdeb.razorpay.common.ratelimit;

public record RateLimitResult(boolean isAllowed, long remainingRequests, long retryAfterSeconds) {
    public static RateLimitResult allowed(long remainingRequests) {
        return new RateLimitResult(true, remainingRequests, 0);
    }
    public static RateLimitResult denied(long retryAfterSeconds) {
        return new RateLimitResult(false, 0, retryAfterSeconds);
    }
}
