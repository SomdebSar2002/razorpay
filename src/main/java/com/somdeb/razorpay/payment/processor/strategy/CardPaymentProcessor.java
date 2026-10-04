package com.somdeb.razorpay.payment.processor.strategy;

import com.somdeb.razorpay.payment.processor.dto.request.PaymentProcessorRequest;
import com.somdeb.razorpay.payment.processor.dto.response.PaymentProcessorResponse;
import org.springframework.stereotype.Component;

@Component
public class CardPaymentProcessor implements PaymentProcessor {


    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        return null;
    }
}
