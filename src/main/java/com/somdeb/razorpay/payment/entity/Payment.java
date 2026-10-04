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
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @Column(name="merchant_id",nullable = false)
    private UUID merchantId;
    @JoinColumn(name="order_id",nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private OrderRecord order;
    @Column(name="amount",nullable = false)
    private Money amount;
    @Column(nullable = false)
    private String idempotencyKey;
    @Enumerated(EnumType.STRING)
    @Column(name="payment_status",nullable = false)
    private PaymentStatus paymentStatus;
    @Enumerated(EnumType.STRING)
    @Column(name="method",nullable = false)
    private PaymentMethod method;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, Object> paymentDetails;
    @Column(nullable = false)
    private String bankReference;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime refundAt;
    private LocalDateTime capturedAt;
    private LocalDateTime settledAt;
}
