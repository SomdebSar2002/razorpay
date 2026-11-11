package com.somdeb.razorpay.payment.statemachine;

import com.somdeb.razorpay.common.enums.PaymentEventType;
import com.somdeb.razorpay.common.enums.PaymentStatus;
import com.somdeb.razorpay.payment.processor.strategy.PaymentProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PaymentStateMachine {
    private record Transition(PaymentStatus from, PaymentEventType to)
    {

    }
    private Map<Transition, PaymentStatus> transitions = Map.ofEntries(
            Map.entry(new Transition(PaymentStatus.CREATED,PaymentEventType.AUTHORIZE_ATTEMPT),PaymentStatus.AUTHORIZING),
            Map.entry(new Transition(PaymentStatus.AUTHORIZING,PaymentEventType.AUTHORIZE_SUCCESS),PaymentStatus.AUTHORIZED),
            Map.entry(new Transition(PaymentStatus.AUTHORIZING,PaymentEventType.AUTHORIZE_FAIL),PaymentStatus.FAILED),
            Map.entry(new Transition(PaymentStatus.AUTHORIZED, PaymentEventType.CAPTURE_REQUEST),PaymentStatus.CAPTURING),
            Map.entry(new Transition(PaymentStatus.CAPTURING,PaymentEventType.CAPTURE_SUCCESS),PaymentStatus.CAPTURED),
            Map.entry(new Transition(PaymentStatus.CAPTURED,PaymentEventType.SETTLE),PaymentStatus.SETTLED),
            Map.entry(new Transition(PaymentStatus.CAPTURING,PaymentEventType.CAPTURE_FAIL),PaymentStatus.AUTHORIZED),
            Map.entry(new Transition(PaymentStatus.CAPTURED,PaymentEventType.REFUND_INIT),PaymentStatus.PARTIALLY_REFUNDED),
            Map.entry(new Transition(PaymentStatus.PARTIALLY_REFUNDED,PaymentEventType.REFUND_COMPLETE),PaymentStatus.REFUNDED),
            Map.entry(new Transition(PaymentStatus.CAPTURED,PaymentEventType.REFUND_COMPLETE),PaymentStatus.REFUNDED),
            Map.entry(new Transition(PaymentStatus.CREATED,PaymentEventType.CANCEL),PaymentStatus.CANCELLED),
            Map.entry(new Transition(PaymentStatus.AUTHORIZING,PaymentEventType.CANCEL),PaymentStatus.CANCELLED),
            Map.entry(new Transition(PaymentStatus.AUTHORIZING,PaymentEventType.CAPTURE_TIMEOUT),PaymentStatus.AUTH_EXPIRED),
            Map.entry(new Transition(PaymentStatus.AUTHORIZED,PaymentEventType.CAPTURE_TIMEOUT),PaymentStatus.AUTH_EXPIRED),
            Map.entry(new Transition(PaymentStatus.SETTLED,PaymentEventType.REFUND_INIT),PaymentStatus.PARTIALLY_REFUNDED)
      );
    public PaymentStatus getNextState(PaymentStatus currentState, PaymentEventType eventType) {
        Transition transition = new Transition(currentState, eventType);
        PaymentStatus paymentStatus =  transitions.get(transition);
        if(paymentStatus == null)
        {
            throw new IllegalStateException("Invalid transition from " + currentState + " to " + eventType);
        }
        return paymentStatus;
    }
}
