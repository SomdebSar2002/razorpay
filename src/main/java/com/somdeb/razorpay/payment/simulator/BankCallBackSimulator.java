package com.somdeb.razorpay.payment.simulator;

import com.somdeb.razorpay.common.enums.ChaosMode;
import com.somdeb.razorpay.common.enums.PaymentStatus;
import com.somdeb.razorpay.common.util.RandomizerUtil;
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
    @Scheduled(fixedRateString = "${simulator.bank-callback.fixed-rate-ms:5000}")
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
        SimulatorConfig.MethodSimulatorConfig methodSimulatorConfig = simulatorConfig.getMethodConfig(payment.getMethod());
        LocalDateTime dueAt = dueAt(payment, methodSimulatorConfig);
        if(LocalDateTime.now().isBefore(dueAt)) {
            return;
        }
        ChaosMode chaosMode = simulatorConfig.getChaosMode();
        switch (chaosMode)
        {
            case NORMAL,SLOW -> {
                resolve(payment, true);
            }
            case FAILURE -> {
                resolve(payment, false);
            }
            case SUCCESS -> {
                resolve(payment, true);
            }
            case TIMEOUT -> {
               log.debug("Request timeout for payment: {}", payment.getId());
            }
        }
    }
    private void resolve(Payment payment, boolean success) {
        if(success) {
            String bankRef = "bank-ref-" + RandomizerUtil.randombase64(8);
            paymentService.resolveAuthorization(payment.getId(), true, bankRef,null,null);
        } else {
            paymentService.resolveAuthorization(payment.getId(), false, null,"SIMULATION_BANK_ERR_CODE","Declined by simulated bank");
        }
    }
    private LocalDateTime dueAt(Payment payment, SimulatorConfig.MethodSimulatorConfig methodConfig) {
         int range = methodConfig.getMaxDelaySeconds() - methodConfig.getMinDelaySeconds();
         int delay = methodConfig.getMinDelaySeconds() + Math.abs(payment.getId().hashCode()) % (range+1);
         if(simulatorConfig.getChaosMode() == ChaosMode.SLOW) {
                delay *= 2;
         }
         return payment.getCreatedAt().plusSeconds(delay);
    }
}
