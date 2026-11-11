package com.somdeb.razorpay.payment.statemachine;

import com.somdeb.razorpay.common.enums.PaymentActor;
import com.somdeb.razorpay.common.enums.PaymentEventType;
import com.somdeb.razorpay.common.enums.PaymentStatus;
import com.somdeb.razorpay.payment.entity.Payment;
import com.somdeb.razorpay.payment.entity.PaymentTransitionLog;
import com.somdeb.razorpay.payment.processor.PaymentProcessorRouter;
import com.somdeb.razorpay.payment.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentTransitionService {
    private final PaymentStateMachine paymentStateMachine;
    private final PaymentTransitionLogRepository paymentTransitionLogRepository;

    @Transactional
    public PaymentStatus transition(Payment payment, PaymentEventType event) {
        PaymentStatus currentStatus = payment.getStatus();
        PaymentStatus newStatus = paymentStateMachine.getNextState(currentStatus, event);
        log.info("Transitioned from {} to {} on event {}", currentStatus, newStatus, event);
        PaymentTransitionLog transitionLog = PaymentTransitionLog.builder()
                .fromStatus(currentStatus)
                .payment(payment)
                .paymentActor(PaymentActor.SYSTEM)
                .reason("Transitioned from " + currentStatus + " to " + newStatus + " on event " + event)
                .occurredAt(LocalDateTime.now())
                .toStatus(newStatus)
                .event(event)
                .build();
        payment.setStatus(newStatus);
        paymentTransitionLogRepository.save(transitionLog);
        return newStatus;
    }
}
