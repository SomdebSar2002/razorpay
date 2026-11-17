package com.somdeb.razorpay.merchant.api;

import com.somdeb.razorpay.common.dto.WebhookTarget;
import com.somdeb.razorpay.merchant.service.WebhookConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;


public interface MerchantWebhookApi {
    public List<WebhookTarget> getActiveConfigsForEvent(UUID merchantId, String eventType);


}
