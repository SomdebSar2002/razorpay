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
@RequiredArgsConstructor
@Slf4j
public class UpiPaymentAdapter implements PaymentAdapter {
    private final PaymentProcessorRouter paymentProcessorRouter;
    @Override
    public PaymentResult initiate(PaymentRequest request) {
        PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.nonCard(request.paymentId(), request.orderId(), PaymentMethod.UPI, request.amount(), request.methodDetails());
        PaymentProcessorResponse paymentProcessorResponse = paymentProcessorRouter.charge(paymentProcessorRequest);
        try{
            return switch (paymentProcessorResponse) {
                case PaymentProcessorResponse.Pending pending ->  new PaymentResult.Pending(pending.processorReference());

                case PaymentProcessorResponse.Failure failure ->  new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());

                case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
            };
        }
        catch(Exception e)
        {
            log.warn("UPI Payment Adapter failed to process payment request for paymentId: {}, orderId: {}, merchantId: {}. Error: {}", request.paymentId(), request.orderId(), request.merchantId(), e.getMessage());
            return new PaymentResult.Failure("UPI_ADAPTER_ERROR", "Failed to process UPI payment request");
        }
    }

    @Override
    public PaymentResult capture(String paymentId) {
        return null;
    }


}
