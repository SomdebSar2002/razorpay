package com.somdeb.razorpay.Vault.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardToken extends BaseEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;

    private String token;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="card_token_id", nullable = false)
    private CardToken cardToken;
    @Column(nullable = false)
    private UUID customerId;
    @Column(nullable = false)
    private UUID merchantId;

}
