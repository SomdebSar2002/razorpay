package com.somdeb.razorpay.payment.gateway.dto.response;

public sealed interface PaymentResult permits PaymentResult.Pending, PaymentResult.Success, PaymentResult.Failure {
    record Pending(String processorReference) implements PaymentResult {}
    record Success(String bankReference) implements PaymentResult {}
    record Failure(String errorCode, String errorDescription) implements PaymentResult {}
}
