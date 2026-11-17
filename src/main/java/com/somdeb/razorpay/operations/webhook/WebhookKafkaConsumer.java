package com.somdeb.razorpay.operations.webhook;

import com.somdeb.razorpay.common.dto.WebhookTarget;
import com.somdeb.razorpay.common.enums.WebhookEventStatus;
import com.somdeb.razorpay.common.util.SignerUtil;
import com.somdeb.razorpay.merchant.api.MerchantWebhookApi;
import com.somdeb.razorpay.operations.entity.WebhookEvent;
import com.somdeb.razorpay.operations.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookKafkaConsumer {

    private final SignerUtil signerUtil;
    private final ObjectMapper objectMapper;
    private final MerchantWebhookApi merchantWebhookApi;
    private final WebhookEventRepository webhookEventRepository;
    private final WebhookRetryQueue webhookRetryQueue;
    @KafkaListener(topics={
            "{app.kafka.topics.payments:payments.events}",
            "{app.kafka.topics.orders:orders.events}",
            "{app.kafka.topics.refunds:refunds.events}",
            "{app.kafka.topics.settlements:settlements.events}"
    })
    @Transactional
    public void onWebhookEvent(ConsumerRecord<String, Map<String,Object>> record, Acknowledgment ack) {
        Map<String, Object> event = record.value();
        Map<String, Object> data = (Map<String, Object>) event.get("data");
        String eventType = (String) event.get("eventType");
        Object merchantIdRaw = data.get("merchantId");
        if(merchantIdRaw == null) {
            log.warn("Received webhook event with missing merchantId: {}", event);
            ack.acknowledge();
            return;
        }
        String merchantId = merchantIdRaw.toString();
        log.info("Received webhook event: {} for merchant: {}", eventType, merchantId);
        List<WebhookTarget> webhookTargets = merchantWebhookApi.getActiveConfigsForEvent(UUID.fromString(merchantId), eventType);
        if(webhookTargets.isEmpty()) {
            log.info("No active webhook targets found for merchant: {} and event: {}", merchantId, eventType);
            ack.acknowledge();
            return;
        }
        Map<String, Object> payload = Map.of(
                "eventType", eventType,
                "data", data
        );
        String payloadJson = objectMapper.writeValueAsString(payload);
        for(WebhookTarget target : webhookTargets) {
            try {
                String signature = signerUtil.sign(payloadJson, target.secret());
                WebhookEvent webhookEvent = WebhookEvent.builder()
                        .merchantId(UUID.fromString(merchantId))
                        .eventType(eventType)
                        .payload(data)
                        .targetUrl(target.targetUrl())
                        .signature(signature)
                        .status(WebhookEventStatus.PENDING)
                        .build();

                webhookEventRepository.save(webhookEvent);
                webhookRetryQueue.enqueue(webhookEvent.getId(), webhookEvent.getNextRetryAt());
            } catch (Exception e) {
                log.error("Failed to process webhook event at offset: {} for event: {}", record.offset(), eventType, e);
            }
        }
        ack.acknowledge();
    }
}
