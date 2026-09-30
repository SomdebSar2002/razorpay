package com.somdeb.razorpay.merchant.dto.request;

import com.somdeb.razorpay.common.enums.BusinessType;
import jakarta.persistence.EmbeddedId;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MerchantRequest (
        @NotNull(message = "Name cannot be null")
    String name,
    @Email @NotNull(message = "Email cannot be null")
    String email,
    @NotNull(message = "Password cannot be null")
    String password,
    @NotNull(message = "Phone cannot be null")
    String phone,
    @Min(value = 8, message = "Business name should be at least 8 characters") @NotNull(message = "Business name cannot be null")
    String businessName,
    @NotNull(message = "Business type cannot be null")
        BusinessType businessType

){

}
