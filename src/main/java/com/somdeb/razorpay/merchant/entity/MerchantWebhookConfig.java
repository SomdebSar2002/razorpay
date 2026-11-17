package com.somdeb.razorpay.merchant.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "merchant_webhook_config",
        indexes = {
                @Index(name = "idx_webhook_merchant_id", columnList = "merchant_id, enabled")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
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
    private String webhookSecret;
    @Column(nullable = false)
    private boolean enabled=false;
    //here event types can be of multiple types like payment.captured, payment.failed, order.paid etc. So we can store it as a comma separated string or as a JSON array. For simplicity, we will store it as a comma separated string.
    @Column(length = 255)
    private String eventType;

    public boolean isSubscribedToEvent(String eventType) {
        if(this.eventType==null || this.eventType.isEmpty()){
            return true;
        }
        for (String type : this.eventType.split(",")) {
            String trimmed = type.trim();
            if (trimmed.equalsIgnoreCase("ALL") || trimmed.equalsIgnoreCase(eventType)) {
                return true;
            }
        }
        return false;
    }
}
