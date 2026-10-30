package com.somdeb.razorpay.merchant.mapper;

import com.somdeb.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.somdeb.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.somdeb.razorpay.merchant.dto.response.MerchantResponse;
import com.somdeb.razorpay.merchant.entity.Merchant;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MerchantMapper {

    Merchant toEntityFromSignUpRequest(MerchantSignUpRequest request);

    MerchantResponse toResponse(Merchant merchant);
}
