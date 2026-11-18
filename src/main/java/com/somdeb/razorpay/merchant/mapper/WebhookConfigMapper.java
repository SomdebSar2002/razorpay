package com.somdeb.razorpay.merchant.mapper;

import com.somdeb.razorpay.merchant.dto.response.WebhookConfigResponse;
import com.somdeb.razorpay.merchant.entity.MerchantWebhookConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WebhookConfigMapper {

    @Mapping(target = "secret", source = "rawSecret")
    @Mapping(target = "url", source = "webhookConfig.targetUrl")
    @Mapping(target = "eventTypes", source = "webhookConfig.eventType")
    @Mapping(target = "active", source = "webhookConfig.enabled")
    WebhookConfigResponse toResponse(MerchantWebhookConfig webhookConfig, String rawSecret);
}
