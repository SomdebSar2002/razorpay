package com.somdeb.razorpay.payment.dto.request;

import com.somdeb.razorpay.common.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record InitiatePaymentRequest(
        @NotNull(message = "order id can not be null")
        UUID orderId,
        @NotNull(message = "payment method is required")
        PaymentMethod methods,
        Map<String,Object> methodDetails

) {
}
