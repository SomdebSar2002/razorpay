package com.somdeb.razorpay.payment.service;

import com.somdeb.razorpay.payment.dto.request.InitiatePaymentRequest;
import com.somdeb.razorpay.payment.dto.response.PaymentResponse;
import jakarta.validation.Valid;

import java.util.UUID;

public interface PaymentService {
    PaymentResponse initiatePayment(UUID merchantId, @Valid InitiatePaymentRequest request);

    PaymentResponse capture(UUID merchantId, String paymentId);
}
