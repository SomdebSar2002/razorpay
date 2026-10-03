package com.somdeb.razorpay.operations.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import com.somdeb.razorpay.payment.entity.Payment;
import jakarta.persistence.*;

@Entity
@Table(name="settlement_payment")
public class SettlementPayment extends BaseEntity {
    @EmbeddedId
    private SettlementPaymentId settlementPaymentId;
    @MapsId("settlementId")
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="settlement_id",nullable = false)
    private Settlement settlement;

    @MapsId("paymentId")
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="payment_id",nullable = false)
    private Payment payment;
}
