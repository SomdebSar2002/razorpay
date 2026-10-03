package com.somdeb.razorpay.operations.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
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
public class DLQEvent extends BaseEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @JoinColumn(name = "webhook_event_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private WebhookEvent webhookEvent;
    @Column(name="merchant_id",nullable = false)
    private UUID merchantId;
    private String finalErrorMessage;
    @Column(nullable = false)
    private LocalDateTime movedAt;
    @Column(nullable = false)
    private LocalDateTime replayedAt;
}
