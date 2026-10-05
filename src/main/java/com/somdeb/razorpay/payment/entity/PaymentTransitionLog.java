package com.somdeb.razorpay.payment.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import com.somdeb.razorpay.common.enums.PaymentActor;
import com.somdeb.razorpay.common.enums.PaymentEventType;
import com.somdeb.razorpay.common.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="payment_transition_log",indexes = {
        @Index(name="idx_payment_transition_log_payment_id",columnList = "payment_id"),

})
@Builder
public class PaymentTransitionLog extends BaseEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;
    @Column(nullable = false, length = 50)
    private PaymentStatus fromStatus;
    @Column(nullable = false, length = 50)
    private PaymentStatus toStatus;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentEventType event;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length=20)
    private PaymentActor paymentActor;
    @Column(nullable = false, length = 500)
    private String reason;
    @Column(nullable = false)
    private LocalDateTime occurredAt;
}
