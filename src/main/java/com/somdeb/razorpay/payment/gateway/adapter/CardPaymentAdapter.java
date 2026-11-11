package com.somdeb.razorpay.payment.gateway.adapter;

import com.somdeb.razorpay.Vault.service.VaultService;
import com.somdeb.razorpay.payment.dto.response.PaymentResponse;
import com.somdeb.razorpay.payment.gateway.dto.request.PaymentRequest;
import com.somdeb.razorpay.payment.gateway.dto.response.PaymentResult;
import com.somdeb.razorpay.payment.processor.PaymentProcessorRouter;
import com.somdeb.razorpay.payment.processor.dto.request.PaymentProcessorRequest;
import com.somdeb.razorpay.payment.processor.dto.response.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class CardPaymentAdapter implements  PaymentAdapter {
     private final VaultService vaultService;

    @Override
    public PaymentResult initiate(PaymentRequest request) {
        log.info("initiating card payment for request: {}", request);
        String token = request.methodDetails().get("token").toString();
        PaymentProcessorResponse response = vaultService.charge(request.paymentId(), request.amount(), token, request.methodDetails());
        return switch(response){
            case PaymentProcessorResponse.Success success -> new PaymentResult.Success( success.bankReference());
            case PaymentProcessorResponse.Failure failure -> new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
            case PaymentProcessorResponse.Pending pending -> new PaymentResult.Pending(pending.processorReference());
        };
    }



    @Override
    public PaymentResult capture(String paymentId) {
        return new PaymentResult.Success("CARD_REF");
    }
}
