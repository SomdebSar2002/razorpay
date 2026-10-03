package com.somdeb.razorpay.payment.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import com.somdeb.razorpay.common.entity.Money;
import com.somdeb.razorpay.common.enums.RefundStatus;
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
public class Refund extends BaseEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="payment_id",nullable = false)
    private Payment payment;
    @Column(name="merchant_id",nullable = false)
    private UUID merchantId;
    @Column(nullable = false)
    private Money amount;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RefundStatus status;
    @Column(length = 500,nullable = false)
    private String bankReference;
    @Column(length=255,nullable = false)
    private String errorCode;
    @Column(length=200,nullable = false)
    private String errorMessage;
    @Column(nullable = false)
    private LocalDateTime processedAt;
}
