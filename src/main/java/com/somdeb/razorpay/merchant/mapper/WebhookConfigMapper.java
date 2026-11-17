package com.somdeb.razorpay.merchant.mapper;

import com.somdeb.razorpay.merchant.dto.response.WebhookConfigResponse;
import com.somdeb.razorpay.merchant.entity.MerchantWebhookConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WebhookConfigMapper {


    @Mapping(target = "webhookSecret", source = "rawSecret")
    WebhookConfigResponse toResponse(MerchantWebhookConfig webhookConfig,String rawSecret);
}
