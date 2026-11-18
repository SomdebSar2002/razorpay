package com.somdeb.razorpay.operations.webhook;

import com.somdeb.razorpay.common.enums.WebhookEventStatus;
import com.somdeb.razorpay.operations.entity.WebhookEvent;
import com.somdeb.razorpay.operations.repository.WebhookEventRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.rsocket.annotation.ConnectMapping;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookDeliverySchedular {

    private final WebhookRetryQueue webhookRetryQueue;
    private final WebhookEventRepository webhookEventRepository;
    private final WebhookDeliveryExecutor executor;
    private ExecutorService executorService;

    @PostConstruct
    void init() {
        executorService = Executors.newVirtualThreadPerTaskExecutor();
    }
    @PreDestroy
    void shutdown() {
        executorService.shutdown();
    }
    @Value("${app.webhook.delivery.poll-batch-size:100}")
    private int batchSize=100;

    @Scheduled(fixedDelay = 1000)
    public void pollAndEnqueue() {
        log.info("Polling for pending webhook events to enqueue for delivery");
        Set<UUID> pendingEventIds = webhookRetryQueue.pollDueEvents(batchSize);
        if(pendingEventIds.isEmpty()) {
            return;
        }
        for(UUID eventID: pendingEventIds) {
            executorService.submit(() -> {
                executor.executeDelivery(eventID);
            });
        }
    }
    @Scheduled(fixedDelay = 10000)
    public void reconcileFromDatabase() {

        // Fetch pending events from database and enqueue them
        LocalDateTime now = LocalDateTime.now();
        List<WebhookEvent> pendingEvents = webhookEventRepository.findByStatusAndNextRetryAtBefore(WebhookEventStatus.PENDING, now);
        for(WebhookEvent event : pendingEvents) {
            webhookRetryQueue.enqueueIfAbsent(event.getId(),event.getNextRetryAt());
        }

    }


}
