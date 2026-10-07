package com.somdeb.razorpay.Vault.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import com.somdeb.razorpay.common.enums.CardBrand;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VaultCard extends BaseEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private byte[] encryptedDek;
    @Column(nullable = false)
    private byte[] encryptedPan;
    @Column(nullable = false,length = 4)
    private String lastFour;
    @Column(nullable = false)
    private CardBrand brand;
    @Column(nullable = false)
    private String bin;
    @Column(nullable = false)
    private int expiryMonth;
    @Column(nullable = false)
    private int expiryYear;

}
