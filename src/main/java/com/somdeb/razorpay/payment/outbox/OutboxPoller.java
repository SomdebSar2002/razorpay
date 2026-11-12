package com.somdeb.razorpay.payment.outbox;

import com.somdeb.razorpay.common.config.KafkaConfig;
import com.somdeb.razorpay.common.enums.OutboxEventStatus;
import com.somdeb.razorpay.payment.entity.OutboxEvent;
import com.somdeb.razorpay.payment.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPoller {
    private final OutboxEventRepository outboxEventRepository;
    private final KafkaConfig kafkaConfig;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final OutBoxResultHandler outBoxResultHandler;
    @Scheduled(fixedDelay = 5000)
    public void pollOutboxEvents() {
        List<OutboxEvent> pendingEvents = outboxEventRepository.findByStatusOrderByCreatedAtAsc(OutboxEventStatus.PENDING);
        for(OutboxEvent event : pendingEvents) {
            try {
                String topic = kafkaConfig.getTopic(event.getAggregateType());
                log.info("Publishing outbox event: {} to topic: {}", event.getId(), topic);
                String key = findMerchant(event.getPayload());
                Map<String, Object> body = Map.of(
                        "eventType", event.getEventType(),
                        "aggregateType", event.getAggregateType().name(),
                        "aggregateId", event.getAggregateId().toString(),
                        "payload", event.getPayload()
                );

                kafkaTemplate.send(topic, key, body).get(5, TimeUnit.SECONDS);
                outBoxResultHandler.handleSuccess(event);
            } catch (Exception e) {
                log.error("Failed to publish outbox event: {}", event.getId(), e);
                outBoxResultHandler.handleFailure(event, e.getMessage());
            }
        }
    }
    private String findMerchant(Map<String, Object> payload) {
        if(payload.containsKey("merchantId")) {
            return payload.get("merchantId").toString();
        }
        return null;
    }
}
