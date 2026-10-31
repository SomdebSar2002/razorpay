package com.somdeb.razorpay.payment.controller;

import com.somdeb.razorpay.merchant.security.MerchantContext;
import com.somdeb.razorpay.payment.dto.request.InitiatePaymentRequest;
import com.somdeb.razorpay.payment.dto.response.PaymentResponse;
import com.somdeb.razorpay.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    private final MerchantContext merchantContext;

    @PostMapping("/initiate")
    public ResponseEntity<PaymentResponse> initiatePayment(@Valid @RequestBody InitiatePaymentRequest request){
        UUID merchantId = merchantContext.getMerchantId();
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.initiatePayment(merchantId,request));
    }
    @PostMapping("/{paymentId}/capture")
    public ResponseEntity<PaymentResponse> capturePayment(@PathVariable String paymentId) {
        UUID merchantId = merchantContext.getMerchantId();
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.capture(merchantId, paymentId));
    }
}
