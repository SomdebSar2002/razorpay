package com.somdeb.razorpay.payment.gateway.adapter;

import com.somdeb.razorpay.common.enums.PaymentMethod;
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
public class NetBankingAdapter  implements PaymentAdapter {
    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    public PaymentResult initiate(PaymentRequest request) {
        PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.nonCard(request.paymentId(), request.orderId(), PaymentMethod.NETBANKING, request.amount(), request.methodDetails());
        PaymentProcessorResponse paymentProcessorResponse = paymentProcessorRouter.charge(paymentProcessorRequest);
        try {
            return switch (paymentProcessorResponse) {
                case PaymentProcessorResponse.Pending pending ->
                        new PaymentResult.Pending(pending.processorReference());
                case PaymentProcessorResponse.Failure failure ->
                        new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
                case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
            };
        } catch (Exception e) {
            log.warn("Error while processing NetBanking payment for request {}: {}", request, e.getMessage());
            return new PaymentResult.Failure("NETBANKING_ERROR", e.getMessage());
        }
    }

    @Override
    public PaymentResult capture(String paymentId) {
        return null;
    }

}

