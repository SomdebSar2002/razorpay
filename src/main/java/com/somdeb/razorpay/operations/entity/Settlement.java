package com.somdeb.razorpay.operations.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import com.somdeb.razorpay.common.entity.Money;
import com.somdeb.razorpay.common.enums.SettlementStatus;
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
public class Settlement extends BaseEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @Column(name="merchant_id",nullable = false)
    private UUID merchantId;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name="amount", column=@Column(name="gross_amount",nullable = false)),
            @AttributeOverride(name="currency", column=@Column(name="gross_currency",nullable = false))
    })
    private Money grossAmount;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name="amount", column=@Column(name="refunded_amount",nullable = false)),
            @AttributeOverride(name="currency", column=@Column(name="refunded_currency",nullable = false))
    })
    private Money refundedAmount;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name="amount", column=@Column(name="fee_amount",nullable = false)),
            @AttributeOverride(name="currency", column=@Column(name="fee_currency",nullable = false))
            })
    private Money FeeAmount;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name="amount", column=@Column(name="gst_amount",nullable = false)),
            @AttributeOverride(name="currency", column=@Column(name="gst_currency",nullable = false))
    })
    private Money gstAmount;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name="amount", column=@Column(name="net_amount",nullable = false)),
            @AttributeOverride(name="currency", column=@Column(name="net_currency",nullable = false))
    })
    private Money netAmount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SettlementStatus status;
    private String bankReferenceNumber;
    private String failueReason;
    private LocalDateTime processedAt;
}
