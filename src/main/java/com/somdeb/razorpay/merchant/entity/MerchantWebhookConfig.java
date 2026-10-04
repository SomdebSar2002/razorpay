package com.somdeb.razorpay.merchant.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Table(name="merchant_webhook_config",indexes = {
        @Index(name="idx_merchant_webhook_config_merchant_id",columnList = "merchant_id,enabled")
})
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MerchantWebhookConfig extends BaseEntity {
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
    //here event types can be of multiple types like payment.captured, payment.failed, order.paid etc. So we can store it as a comma separated string or as a JSON array. For simplicity, we will store it as a comma separated string.
    @Column(length = 255)
    private String eventType;
}
