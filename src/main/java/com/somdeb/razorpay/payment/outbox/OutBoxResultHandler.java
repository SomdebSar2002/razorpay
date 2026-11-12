package com.somdeb.razorpay.payment.outbox;

import com.somdeb.razorpay.common.enums.OutboxEventStatus;
import com.somdeb.razorpay.payment.entity.OutboxEvent;
import com.somdeb.razorpay.payment.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class OutBoxResultHandler {

    private final OutboxEventRepository outboxEventRepository;
    @Value("${kafka.topic.max.retries:3}")
    private Integer MAX_ATTEMPTS;

    @Transactional
    public void handleSuccess(OutboxEvent event) {
        event.setStatus(OutboxEventStatus.PUBLISHED);
        event.setPublishedAt(LocalDateTime.now());
        outboxEventRepository.save(event);
    }

    @Transactional
    public void handleFailure(OutboxEvent event,String errorMessage) {
        int attempts = event.getRetryCount() + 1;
        event.setRetryCount(attempts);
        event.setLastError(errorMessage.length() > 1000 ? errorMessage.substring(0, 1000) : errorMessage);
        if (attempts >= MAX_ATTEMPTS) {
            event.setStatus(OutboxEventStatus.FAILED);
        }
        outboxEventRepository.save(event);
    }

}
