package com.somdeb.razorpay.payment.controller;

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
    private final UUID merchantId = UUID.fromString("03cc49f8-6f4e-4918-9385-ab79ead543de"); //TODO: Set the merchantId from the authenticated merchant context

    @PostMapping("/initiate")
    public ResponseEntity<PaymentResponse> initiatePayment(@Valid @RequestBody InitiatePaymentRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.initiatePayment(merchantId,request));
    }
    @PostMapping("/{paymentId}/capture")
    public ResponseEntity<PaymentResponse> capturePayment(@PathVariable String paymentId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.capture(merchantId, paymentId));
    }
}
