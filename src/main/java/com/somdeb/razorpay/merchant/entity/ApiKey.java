package com.somdeb.razorpay.merchant.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import com.somdeb.razorpay.common.enums.Environment;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "api_key", indexes = {
        @Index(name = "idx_api_key_key_merchant_environment", columnList = "merchant_id, environment,enabled")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiKey extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @JoinColumn(name="merchant_id",nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Merchant merchant;
    @Column(nullable = false,length = 500)
    private String keySecretHash;
    @Column(length = 500)
    private String previousKeySecretHash;
    @Column(nullable = false,length = 50,unique = true)
    private String keyId;
    @Column(nullable = false,length = 10)
    @Enumerated(EnumType.STRING)
    private Environment environment;
    @Column(nullable = false)
    @Builder.Default
    private boolean enabled=true;
    private LocalDateTime lastUsedAt;
    private LocalDateTime rotatedAt;
    private LocalDateTime gracePeriodExpiresAt;
    public boolean isInGracePeriod() {
        return gracePeriodExpiresAt != null && LocalDateTime.now().isBefore(gracePeriodExpiresAt);
    }

}
