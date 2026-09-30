package com.somdeb.razorpay.common.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String errorCode,
        String errorMessage,
        LocalDateTime Timestamp,
        List<Fields> errorFields
) {
    public record Fields(
            String field,
            String message
    ) {
    }
    public static ErrorResponse of(
            String errorCode,
            String errorMessage,
            List<Fields> errorFields
    ) {
        return new ErrorResponse(errorCode, errorMessage, LocalDateTime.now(), errorFields);
    }
    public static ErrorResponse of(String errorCode, String errorMessage) {
        return new ErrorResponse(errorCode, errorMessage, LocalDateTime.now(), null);
    }
}
