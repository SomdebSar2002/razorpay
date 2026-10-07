package com.somdeb.razorpay.payment.processor.strategy;

import com.somdeb.razorpay.payment.processor.dto.request.PaymentProcessorRequest;
import com.somdeb.razorpay.payment.processor.dto.response.PaymentProcessorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CardPaymentProcessor implements PaymentProcessor {
    private final String PAN_CARD_DECLINED="45454545454545";
    private final String PAN_CARD_REJECTED="34343334343434";

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        String pan = request.pan();
        if(pan.equals(PAN_CARD_DECLINED)){
            return new PaymentProcessorResponse.Failure("CARD_DECLINED", "Card was declined by the bank");
        } else if(pan.equals(PAN_CARD_REJECTED)){
            return new PaymentProcessorResponse.Failure("CARD_REJECTED", "Card was rejected by the bank");
        } else {
            return new PaymentProcessorResponse.Success("processor-ref-123", "bank-ref-456");
        }
    }
}
