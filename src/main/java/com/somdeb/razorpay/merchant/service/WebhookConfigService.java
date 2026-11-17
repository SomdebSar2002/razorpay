package com.somdeb.razorpay.merchant.service;

import com.somdeb.razorpay.merchant.dto.request.UpdateWebhookConfigRequest;
import com.somdeb.razorpay.merchant.dto.response.WebhookConfigResponse;

import java.util.List;
import java.util.UUID;

public interface WebhookConfigService {

    WebhookConfigResponse createWebhookConfig(UUID merchantId, UpdateWebhookConfigRequest webhookConfigRequest);
    List<WebhookConfigResponse> getAllWebhookConfigs(UUID merchantId);
    WebhookConfigResponse getWebhookConfigById(UUID merchantId, UUID id);
    WebhookConfigResponse updateWebhookConfig(UUID merchantId, UUID id, UpdateWebhookConfigRequest webhookConfigRequest);
    void deleteWebhookConfig(UUID merchantId, UUID id);
}
