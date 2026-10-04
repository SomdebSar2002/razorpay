package com.somdeb.razorpay.merchant.mapper;

import com.somdeb.razorpay.merchant.dto.response.ApiKeyResponse;
import com.somdeb.razorpay.merchant.entity.ApiKey;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ApiMapper {
    ApiKeyResponse toApiKeyResponse(ApiKey apiKey);
}
