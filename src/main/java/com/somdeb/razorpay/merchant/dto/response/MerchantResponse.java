package com.somdeb.razorpay.merchant.dto.response;

import com.somdeb.razorpay.common.enums.BusinessType;
import com.somdeb.razorpay.common.enums.MerchantStatus;
import lombok.Builder;

import java.util.UUID;
@Builder
public record MerchantResponse(
    UUID id,
    String name,
    String email,
    String phone,
    String businessName,
    BusinessType businessType,
    MerchantStatus status
) {
}
