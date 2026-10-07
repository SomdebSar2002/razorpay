package com.somdeb.razorpay.payment.processor.strategy;

import com.somdeb.razorpay.common.util.RandomizerUtil;
import com.somdeb.razorpay.payment.processor.dto.request.PaymentProcessorRequest;
import com.somdeb.razorpay.payment.processor.dto.response.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static java.util.UUID.randomUUID;

@Component
public class UpiPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        final String VPA_CODE_FAIL = "fail@oksbi";
        String bankCode = request.methodDetails()!=null?request.methodDetails().get("bank_code").toString():null;
        if(VPA_CODE_FAIL.equals(bankCode)){
            return new PaymentProcessorResponse.Failure("VPA_CODE_FAIL", "Payment failed due to invalid VPA code.");
        }
        String processorReference ="UPI_PROCESSOR_REF_" + randomUUID().toString();
        String bankReference = "UPI_BANK_REF_" + RandomizerUtil.randombase64(10);
        PaymentProcessorResponse.Success successResponse = new PaymentProcessorResponse.Success(processorReference, bankReference);
        return successResponse;
    }
}
