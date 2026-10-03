package com.somdeb.razorpay.operations.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import com.somdeb.razorpay.common.enums.WebhookEventStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookEvent extends BaseEntity {
    @Id
    @GeneratedValue(strategy=jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @JoinColumn(name="merchant_id",nullable = false)
    private UUID merchantId;
    @Column(nullable = false)
    private String eventType;
    @Column(nullable = false)
    private String targetUrl;
    @Column(nullable = false)
    private String payload;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WebhookEventStatus status;
    @Column(nullable = false)
    private int attempts=0;
    private int lastResponseCode;
    @Column(nullable = false)
    private LocalDateTime nextAttemptAt;
    private LocalDateTime lastAttemptedAt;
    private LocalDateTime deliveredAt;
}
