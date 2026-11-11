package com.somdeb.razorpay.merchant.mapper;

import com.somdeb.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.somdeb.razorpay.merchant.dto.response.ApiKeyResponse;
import com.somdeb.razorpay.merchant.entity.ApiKey;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ApiMapper {
    ApiKeyCreateResponse toCreateResponse(ApiKey apiKey);

    List<ApiKeyResponse> toResponseList(List<ApiKey> apiKeyList);
}


