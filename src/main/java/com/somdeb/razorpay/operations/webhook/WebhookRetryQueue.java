package com.somdeb.razorpay.operations.webhook;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class WebhookRetryQueue {

    private final StringRedisTemplate redisTemplate;
    @Value("${app.webhook.delivery.redis-key:webhook-retry}")
    private String redisKey;
    public void enqueue(UUID webhookEventId, LocalDateTime retryTime) {
        long time = getTimestamp(retryTime);
        redisTemplate.opsForZSet().add(redisKey, webhookEventId.toString(), time);
    }

    public Set<UUID> pollDueEvents(int batchSize) {
        long now = getTimestamp(LocalDateTime.now());
        Set<ZSetOperations.TypedTuple<String>> due = redisTemplate.opsForZSet().rangeByScoreWithScores(redisKey, 0, now, 0, batchSize);
        if (due == null || due.isEmpty()) {
            return Set.of();
        }
        due.forEach(tuple -> redisTemplate.opsForZSet().remove(redisKey, tuple.getValue()));
        return due.stream().map(tuple -> UUID.fromString(tuple.getValue())).collect(Collectors.toSet());
    }

    public void enqueueIfAbsent(UUID id, LocalDateTime nextRetryAt) {
        redisTemplate.opsForZSet().addIfAbsent(redisKey, id.toString(), getTimestamp(nextRetryAt));
    }
    public static long getTimestamp(LocalDateTime dateTime) {
        return dateTime.toInstant(ZoneOffset.UTC).toEpochMilli();
    }
}
