package com.somdeb.razorpay.operations.webhook;

import com.somdeb.razorpay.common.enums.WebhookEventStatus;
import com.somdeb.razorpay.operations.entity.DLQEvent;
import com.somdeb.razorpay.operations.entity.WebhookEvent;
import com.somdeb.razorpay.operations.repository.DLQEventRepository;
import com.somdeb.razorpay.operations.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebhookDlqRecorder {
    private final DLQEventRepository webhookDlqRepository;
    private final WebhookEventRepository webhookEventRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordAfterTriesExhausted(WebhookEvent webhookEvent, String errorMessage) {
        webhookEvent.setStatus(WebhookEventStatus.DEAD);
        webhookEventRepository.save(webhookEvent);
        DLQEvent dlqEvent = DLQEvent.builder()
                .webhookEvent(webhookEvent)
                .merchantId(webhookEvent.getMerchantId())
                .finalError(errorMessage)
                .payload(webhookEvent.getPayload())
                .build();
        webhookDlqRepository.save(dlqEvent);

    }

    public void recordConsumerField(ConsumerRecord<String, Map<String, Object>> record, String errorMessage) {
        Map<String, Object> payloadMap = record.value();
        UUID merchantId = null;
        try{
            Map<String, Object> data = (Map<String, Object>) payloadMap.get("payload");
            Object merchantIdraw = data!=null? data.get("merchant_id") : null;
            if(merchantIdraw!=null) {
                merchantId = UUID.fromString(merchantIdraw.toString());
            }
        } catch (Exception e) {
        }
        log.debug("Recording the DLQ event failed becase consumer failed to process the event, merchantId: {}, error: {}", merchantId, errorMessage);
        DLQEvent dlqEvent = DLQEvent.builder()
                .webhookEvent(null)
                .merchantId(merchantId)
                .finalError(errorMessage)
                .payload(payloadMap!=null? payloadMap:Map.of())
                .build();
        webhookDlqRepository.save(dlqEvent);
    }
}
