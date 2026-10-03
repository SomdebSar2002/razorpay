package com.somdeb.razorpay.common.exception;

import lombok.Getter;

@Getter
public class BusinessLogicViolationException extends RuntimeException {
    private final String errorCode;
    public BusinessLogicViolationException(String errorCode,String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
