package com.somdeb.razorpay.payment.gateway.adapter;

import com.somdeb.razorpay.payment.gateway.dto.request.PaymentRequest;
import com.somdeb.razorpay.payment.gateway.dto.response.PaymentResult;
import com.somdeb.razorpay.payment.processor.PaymentProcessorRouter;
import com.somdeb.razorpay.payment.processor.dto.request.PaymentProcessorRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class CardPaymentAdapter implements  PaymentAdapter {
    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    public PaymentResult initiate(PaymentRequest request) {
        log.info("initiating card payment for request: {}", request);

        return null;
    }



    @Override
    public PaymentResult capture(String paymentId) {
        return null;
    }
}
