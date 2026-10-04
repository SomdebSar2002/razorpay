package com.somdeb.razorpay.payment.gateway.adapter;

import com.somdeb.razorpay.payment.gateway.dto.request.PaymentRequest;
import com.somdeb.razorpay.payment.gateway.dto.response.PaymentResult;
import org.springframework.stereotype.Component;

@Component
public class NetBankingAdapter  implements PaymentAdapter {
    @Override
    public PaymentResult initiate(PaymentRequest request) {
        return null;
    }
}

