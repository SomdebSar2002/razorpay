package com.somdeb.razorpay.payment.processor.strategy;

import com.somdeb.razorpay.payment.processor.dto.request.PaymentProcessorRequest;
import com.somdeb.razorpay.payment.processor.dto.response.PaymentProcessorResponse;
import org.springframework.stereotype.Component;

import static java.util.UUID.randomUUID;

@Component
public class NetBankingProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        String BANK_CODE_FAILED = "BANK_FAILED";
        String bankCode = request.methodDetails()!=null?request.methodDetails().get("bank_code").toString():null;
        if(BANK_CODE_FAILED.equals(bankCode)){
            return new PaymentProcessorResponse.Failure("BANK_FAILED", "Bank transaction failed");
        }
        String processorReference = "NB"+randomUUID().toString(); // Generate a random UUID for the processor reference
        String bankRef = "https://bank.com/transaction/"+randomUUID().toString(); // Generate a random UUID for the bank reference
        return new PaymentProcessorResponse.Success(processorReference, bankRef);
    }

}
