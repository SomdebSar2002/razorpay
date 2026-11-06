package com.somdeb.razorpay.common.exception;

import lombok.Getter;

@Getter
public class TooManyRequestsException extends RuntimeException {
    private final Long retryAfterSeconds;
    private final Long remaining;

    public TooManyRequestsException(String message, Long retryAfterSeconds, Long remaining) {
        super(message);
        this.retryAfterSeconds = retryAfterSeconds;
        this.remaining = remaining;
    }
}
