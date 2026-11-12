package com.somdeb.razorpay.payment.outbox;

import com.somdeb.razorpay.common.enums.EventAggregateType;
import com.somdeb.razorpay.payment.entity.OutboxEvent;
import com.somdeb.razorpay.payment.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OutboxEventPublisher {

    private final OutboxEventRepository outboxEventRepository;

    public void publishEvent(EventAggregateType aggregateType, UUID aggregateId, String eventType, Map<String, Object> payload) {
        // Save the event to the outbox table
        OutboxEvent outboxEvent = OutboxEvent.builder()
                .aggregateType(aggregateType)
                .aggregateId(aggregateId)
                .eventType(eventType)
                .payload(payload)
                .build();
        outboxEventRepository.save(outboxEvent);
    }
}
