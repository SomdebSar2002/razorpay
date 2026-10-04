package com.somdeb.razorpay.payment.processor.dto.request;

import com.somdeb.razorpay.common.entity.Money;
import com.somdeb.razorpay.common.enums.PaymentMethod;

import java.util.Map;
import java.util.UUID;

public record PaymentProcessorRequest (
        UUID processingId,
        UUID paymentId,
        PaymentMethod method,
        Money amount,
        String pan,
        String expiry,
        Map<String,Object> methodDetails
){

}
