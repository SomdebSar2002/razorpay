package com.somdeb.razorpay.operations.webhook;

import com.somdeb.razorpay.common.enums.WebhookEventStatus;
import com.somdeb.razorpay.operations.entity.WebhookEvent;
import com.somdeb.razorpay.operations.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookDeliveryExecutor {
    private final WebhookDlqRecorder webhookDlqRecorder;
    private final WebhookRetryQueue webhookRetryQueue;
    private final WebhookEventRepository webhookEventRepository;
    private final RestClient restClient;

    private static final List<Duration> BACKOFF = List.of(
            Duration.ofSeconds(5),
            Duration.ofSeconds(10),
            Duration.ofSeconds(30),
            Duration.ofMinutes(1),
            Duration.ofMinutes(5)
    );
    private final int MAX_RETRIES = BACKOFF.size();
    @Value("${webhook.delivery.signature.header:X-Razorpay-Signature}")
    private String signatureHeader;

    @Transactional
    public void executeDelivery(UUID webhookEventId) {
        Optional<WebhookEvent> webhookEvent = webhookEventRepository.findById(webhookEventId);
        if(webhookEvent.isEmpty()){
            log.warn("Webhook event not found for id: {}", webhookEventId);
            return;
        }
        WebhookEvent event = webhookEvent.get();
        if(event.getStatus() == WebhookEventStatus.DEAD||event.getStatus() == WebhookEventStatus.DELIVERED) {
            log.warn("Cannot deliver webhook event with id: {} as it is in status: {}", webhookEventId, event.getStatus());
            return;
        }
        event.setAttempts(event.getAttempts() + 1);
        event.setLastAttemptAt(LocalDateTime.now());
        try{
            var response = restClient.post().uri(event.getTargetUrl())
                    .header(signatureHeader,event.getSignature())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(

                            "event", event.getEventType(),
                            "payload", event.getPayload()
                    ))
                    .retrieve()
                    .toBodilessEntity();
            int statusCode = response.getStatusCode().value();
            event.setLastResponseCode(statusCode);
            if(statusCode >= 200 && statusCode < 300){
                event.setStatus(WebhookEventStatus.DELIVERED);
                event.setDeliveredAt(LocalDateTime.now());
                webhookEventRepository.save(event);
                log.info("Webhook event with id: {} delivered successfully", webhookEventId);
                return;
            }
            handleFailedDelivery(event, "HTTP" +statusCode);
        }
        catch (RestClientException e)
        {
            log.error("RestClientException occured for event id: {}. Error: {}", webhookEventId, e.getMessage());
            event.setLastResponseBody(e.getMessage());
            handleFailedDelivery(event, e.getMessage());

        }

    }
    private void handleFailedDelivery(WebhookEvent event, String errorMessage) {
        if(event.getAttempts() >= MAX_RETRIES){
            event.setStatus(WebhookEventStatus.DEAD);
            webhookDlqRecorder.recordAfterTriesExhausted(event, errorMessage);
            log.error("Webhook event with id: {} moved to DLQ after {} attempts", event.getId(), event.getAttempts());
            return;
        }
        Duration backoffDuration = BACKOFF.get(event.getAttempts() - 1);
        event.setStatus(WebhookEventStatus.FAILED);
        LocalDateTime nextAttemptAt = LocalDateTime.now().plus(backoffDuration);
        event.setNextRetryAt(nextAttemptAt);
        webhookEventRepository.save(event);
        webhookRetryQueue.enqueue(event.getId(), nextAttemptAt);
        log.error("Webhook event with id: {} failed to deliver. Scheduled for retry at: {}", event.getId(), nextAttemptAt);
    }
}
