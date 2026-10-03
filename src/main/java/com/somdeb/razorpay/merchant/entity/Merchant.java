package com.somdeb.razorpay.merchant.entity;

import com.somdeb.razorpay.common.entity.BaseEntity;
import com.somdeb.razorpay.common.enums.BusinessType;
import com.somdeb.razorpay.common.enums.MerchantStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Table(name = "merchant",indexes = {
        @jakarta.persistence.Index(name = "idx_merchant_status", columnList = "status")
})
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Merchant extends BaseEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  @Column(nullable = false, length = 200)
  private String name;
  @Column(nullable = false, length = 200)
    private String businessName;
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    private BusinessType businessType;
    @Column(nullable = false, length = 200)
    private String phone;
//    @Column(length = 200)
private String websiteUrl;
    @Column(length = 200,nullable = false)
    private String email;
    @Enumerated(EnumType.STRING)
    @Column(length = 20,nullable = false)
    private MerchantStatus status;
//    @Column(length = 200,nullable = false)
    private String gstId;
//    @Column(length = 200,nullable = false)
    private String pan;
//    @Column(length = 200,nullable = false)
    private String settlementBankAccount;
//    @Column(length = 200,nullable = false)
    private String settlementIfsc;
//    @Column(length = 200,nullable = false)
    private String settlementAccountHolderName;

}
