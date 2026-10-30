package com.somdeb.razorpay.merchant.service;

import com.somdeb.razorpay.merchant.dto.request.ApiKeyRequest;
import com.somdeb.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.somdeb.razorpay.merchant.dto.response.ApiKeyResponse;
import com.somdeb.razorpay.merchant.entity.ApiKey;

import java.util.List;
import java.util.UUID;

public interface ApiKeyService {
    ApiKeyCreateResponse generateApiKey(UUID merchantId, ApiKeyRequest apiKey);

    List<ApiKeyResponse> getApiKeys(UUID merchantId);

    ApiKeyCreateResponse rotateApiKey(UUID merchantId, UUID apiKeyId);

    void disableApiKey(UUID merchantId, UUID apiKeyId);
}
