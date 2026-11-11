package com.somdeb.razorpay.payment.entity;


import com.somdeb.razorpay.common.entity.BaseEntity;
import com.somdeb.razorpay.common.entity.Money;
import com.somdeb.razorpay.common.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
@Entity
@Table(name="order_record",indexes = {
        @Index(name="idx_order_record_id_merchant_id", columnList = "id, merchant_id"),
        @Index(name="idx_order_record_merchant_id", columnList = "merchant_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRecord extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    //no FK due to crossing service boundary
    @Column(name="merchant_id",nullable = false)
    private UUID merchantId;

    @Embedded
    private Money amount;

    @Column(length = 1000)
    private String receipt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private OrderStatus orderStatus=OrderStatus.CREATED;

    @Column(nullable = false)
    @Builder.Default
    private Integer attempts=0;

    @Column(length=200)
    private String processorReference;

    private UUID customerId;

    @JdbcTypeCode((SqlTypes.JSON))
    @Column(columnDefinition = "jsonb")
    private Map<String,Object> notes;

    @Column(name="expires_at",nullable = false)
    private LocalDateTime expiresAt;
}
