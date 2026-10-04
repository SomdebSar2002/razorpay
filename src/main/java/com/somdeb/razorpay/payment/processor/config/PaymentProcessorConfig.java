package com.somdeb.razorpay.payment.processor.config;

import com.somdeb.razorpay.common.enums.PaymentMethod;
import com.somdeb.razorpay.payment.processor.dto.response.PaymentProcessorResponse;
import com.somdeb.razorpay.payment.processor.strategy.CardPaymentProcessor;
import com.somdeb.razorpay.payment.processor.strategy.NetBankingProcessor;
import com.somdeb.razorpay.payment.processor.strategy.PaymentProcessor;
import com.somdeb.razorpay.payment.processor.strategy.UpiPaymentProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class PaymentProcessorConfig {
    private final CardPaymentProcessor cardPaymentProcessor;
    private final UpiPaymentProcessor upiPaymentProcessor;
    private final NetBankingProcessor netBankingProcessor;
    @Bean
    public Map<PaymentMethod, PaymentProcessor> paymentProcessorMap() {
        return Map.of(
                PaymentMethod.CARD, cardPaymentProcessor,
                PaymentMethod.UPI, upiPaymentProcessor,
                PaymentMethod.NETBANKING, netBankingProcessor
        );
    }
}
