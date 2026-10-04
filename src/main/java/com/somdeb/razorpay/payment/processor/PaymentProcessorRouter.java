package com.somdeb.razorpay.payment.processor;

import com.somdeb.razorpay.common.enums.PaymentMethod;
import com.somdeb.razorpay.payment.processor.dto.request.PaymentProcessorRequest;
import com.somdeb.razorpay.payment.processor.dto.response.PaymentProcessorResponse;
import com.somdeb.razorpay.payment.processor.strategy.PaymentProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentProcessorRouter {
    private final Map<PaymentMethod, PaymentProcessor> paymentProcessors;

    public PaymentProcessorResponse getPaymentProcessor(PaymentProcessorRequest request) {
        PaymentMethod paymentMethod = request.method();
         PaymentProcessor paymentProcessor = paymentProcessors.get(paymentMethod);
        if(paymentProcessor == null) {
            throw new IllegalArgumentException("No payment processor found for payment method: " + paymentMethod);
        }
        return paymentProcessor.charge(request);
    }
}
