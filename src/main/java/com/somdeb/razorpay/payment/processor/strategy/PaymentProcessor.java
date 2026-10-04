package com.somdeb.razorpay.payment.processor.strategy;

import com.somdeb.razorpay.payment.processor.dto.request.PaymentProcessorRequest;
import com.somdeb.razorpay.payment.processor.dto.response.PaymentProcessorResponse;

public interface PaymentProcessor {
      PaymentProcessorResponse charge(PaymentProcessorRequest request);
}
