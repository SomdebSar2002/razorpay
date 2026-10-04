package com.somdeb.razorpay.payment.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import com.somdeb.razorpay.common.entity.Money;
import com.somdeb.razorpay.common.enums.PaymentMethod;
import com.somdeb.razorpay.common.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name="payment",indexes = {
        @Index(name="idx_payment_id_order_id", columnList = "order_id"),
        @Index(name="idx_payment_merchant_id", columnList = "merchant_id")
})
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Payment extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderRecord order;

    @Column(nullable = false)
    private UUID merchantId;

    @Embedded
    private Money amount;

    @Column(nullable = false,length = 100)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    @Column(length = 100)
    private String bankReference;

    @Column(length = 100)
    private String processorReference;

    @Column(length = 100)
    private String errorCode;

    @Column(length = 100)
    private String errorDescription;

    private LocalDateTime authorizedAt;
    private LocalDateTime capturedAt;
    private LocalDateTime failedAt;
    private LocalDateTime refundedAt;
    @JdbcTypeCode((SqlTypes.JSON))
    @Column(columnDefinition = "json")
    private Map<String,Object> methodDetails;
    private LocalDateTime settledAt;
}
