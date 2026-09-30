package com.somdeb.razorpay.merchant.service;

import com.somdeb.razorpay.merchant.dto.request.ApiKeyRequest;
import com.somdeb.razorpay.merchant.entity.ApiKey;

import java.util.UUID;

public interface ApiKeyService {
    String generateApiKey(UUID merchantId, ApiKeyRequest apiKey);
}
