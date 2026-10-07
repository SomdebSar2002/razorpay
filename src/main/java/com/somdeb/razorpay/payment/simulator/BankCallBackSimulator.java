package com.somdeb.razorpay.payment.simulator;

import com.somdeb.razorpay.common.enums.PaymentStatus;
import com.somdeb.razorpay.payment.entity.Payment;
import com.somdeb.razorpay.payment.repository.PaymentRepository;
import com.somdeb.razorpay.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class BankCallBackSimulator {
    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    private final SimulatorConfig simulatorConfig;
    @Scheduled(fixedDelayString = "${simulator.bank-callback-delay-ms}:5000")
    public void processCallbacks(){
            log.info("processCallbacks start");
            LocalDateTime currentTime = LocalDateTime.now().minusSeconds(1);
            List<Payment> candidates = paymentRepository.findByStatusAndCreatedAtBefore(PaymentStatus.AUTHORIZING, currentTime);
            if(candidates.isEmpty()) {
                log.info("No candidates found for bank callback simulation");
                return;
            }
            for(Payment payment : candidates) {
                log.info("Simulating bank callback for payment: {}", payment.getId());
                simulateCallBacks(payment);
            }
    }

    private void simulateCallBacks(Payment payment) {

    }
}
