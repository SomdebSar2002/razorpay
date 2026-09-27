package com.somdeb.razorpay.merchant.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Table(name="merchant_webhook_config")
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MerchantWebhookConfig {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @JoinColumn(name="merchant_id",nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Merchant merchant;
    @Column(nullable = false,length = 500)
    private String targetUrl;
    @Column(length = 255)
    private String webhookSecretHash;
    @Column(nullable = false)
    private boolean enabled=false;
    @Column(length = 255)
    private String eventType;
}
