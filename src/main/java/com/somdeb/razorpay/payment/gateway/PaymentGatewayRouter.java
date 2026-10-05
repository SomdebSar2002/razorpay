package com.somdeb.razorpay.payment.gateway;

import com.somdeb.razorpay.common.enums.PaymentMethod;
import com.somdeb.razorpay.payment.gateway.adapter.PaymentAdapter;
import com.somdeb.razorpay.payment.gateway.dto.request.PaymentRequest;
import com.somdeb.razorpay.payment.gateway.dto.response.PaymentResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentGatewayRouter {
    private final Map<PaymentMethod, PaymentAdapter> paymentAdapters;

    public PaymentResult initiate(PaymentRequest paymentRequest) {
        PaymentAdapter paymentAdapter = paymentAdapters.get(paymentRequest.method());
        if (paymentAdapter == null) {
            throw new IllegalArgumentException("No payment adapter found for method: " + paymentRequest.method());
        }
        return paymentAdapter.initiate(paymentRequest);
    }


    public PaymentResult capture(PaymentMethod method, String paymentId) {
        PaymentAdapter paymentAdapter = paymentAdapters.get(method);
        if(paymentAdapter == null) {
            throw new IllegalArgumentException("No payment adapter found for method: " + method);
        }
        return paymentAdapter.capture(paymentId);
    }
}
