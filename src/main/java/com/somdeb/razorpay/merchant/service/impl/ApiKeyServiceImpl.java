package com.somdeb.razorpay.merchant.service.impl;

import com.somdeb.razorpay.common.exception.ResourceNotFoundException;
import com.somdeb.razorpay.common.util.RandomizerUtil;
import com.somdeb.razorpay.merchant.cache.ApiKeyCache;
import com.somdeb.razorpay.merchant.dto.request.ApiKeyRequest;
import com.somdeb.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.somdeb.razorpay.merchant.dto.response.ApiKeyResponse;
import com.somdeb.razorpay.merchant.entity.ApiKey;
import com.somdeb.razorpay.merchant.entity.Merchant;
import com.somdeb.razorpay.merchant.mapper.ApiMapper;
import com.somdeb.razorpay.merchant.repository.ApiKeyRepository;
import com.somdeb.razorpay.merchant.repository.MerchantRepository;
import com.somdeb.razorpay.merchant.service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ApiKeyServiceImpl implements ApiKeyService {
    private final ApiKeyRepository apiKeyRepository;
    private final MerchantRepository merchantRepository;
    private final ApiMapper apiKeyMapper;
    private BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();
    private final ApiKeyCache apiKeyCache;
    @Override
    @Transactional
    public ApiKeyCreateResponse generateApiKey(UUID merchantId, ApiKeyRequest apiKey) {
       //check if the merchantId is valid and exists in the database
        //if valid, generate a new API key and save it to the database
        //return the generated API key
        Merchant merchant =merchantRepository.findById(merchantId).orElseThrow(() -> new ResourceNotFoundException("Merchant", merchantId));
            // Generate and save the API key
        String keyId = "_rzp_" + apiKey.environment().name().toLowerCase() + "-" + RandomizerUtil.randombase64(16);
        String keySecret = RandomizerUtil.randombase64(32);
        ApiKey newApiKey = ApiKey.builder()
                    .keyId(keyId)
                    .keySecretHash(BCRYPT.encode(keySecret))
                    .merchant(merchant)
                .environment(apiKey.environment())
                    .build();
            apiKeyRepository.save(newApiKey);
            return new ApiKeyCreateResponse(
                    newApiKey.getId(),
                    newApiKey.getKeyId(),
                    keySecret,
                    newApiKey.getEnvironment());
    }

    @Override
    public List<ApiKeyResponse> getApiKeys(UUID merchantId) {
        List<ApiKeyResponse> apiKeys = apiKeyMapper.toResponseList(apiKeyRepository.findByMerchant_Id(merchantId));
        return apiKeys;
    }

    @Override
    @Transactional
    public ApiKeyCreateResponse rotateApiKey(UUID merchantId, UUID apiKeyId) {
        ApiKey apiKey = apiKeyRepository.findByIdAndMerchant_Id(apiKeyId, merchantId).orElseThrow(() -> new ResourceNotFoundException("ApiKey", apiKeyId));
        // Generate a new key secret
        String newKeySecret = RandomizerUtil.randombase64(32);
        // Update the API key with the new secret and set the previous secret
        apiKey.setPreviousKeySecretHash(apiKey.getKeySecretHash());
        apiKey.setKeySecretHash(BCRYPT.encode(newKeySecret));
        apiKey.setRotatedAt(java.time.LocalDateTime.now());
        apiKey.setGracePeriodExpiresAt(java.time.LocalDateTime.now().plusHours(24)); // Set grace period to 24 hours
        apiKeyRepository.save(apiKey);

        apiKeyCache.evict(apiKey.getKeyId());
        return new ApiKeyCreateResponse(apiKey.getId(), apiKey.getKeyId(),
                newKeySecret, apiKey.getEnvironment());

    }

    @Override
    @Transactional
    public void disableApiKey(UUID merchantId, UUID apiKeyId) {
            ApiKey apiKey = apiKeyRepository.findByIdAndMerchant_Id(apiKeyId, merchantId).orElseThrow(() -> new ResourceNotFoundException("ApiKey", apiKeyId));
            apiKey.setEnabled(false);
            apiKeyRepository.save(apiKey);
            apiKeyCache.evict(apiKey.getKeyId());
    }


}
