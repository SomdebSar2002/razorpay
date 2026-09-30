package com.somdeb.razorpay.merchant.service.impl;

import com.somdeb.razorpay.common.exception.ResourceNotFoundException;
import com.somdeb.razorpay.merchant.dto.request.ApiKeyRequest;
import com.somdeb.razorpay.merchant.entity.ApiKey;
import com.somdeb.razorpay.merchant.entity.Merchant;
import com.somdeb.razorpay.merchant.repository.ApiKeyRepository;
import com.somdeb.razorpay.merchant.repository.MerchantRepository;
import com.somdeb.razorpay.merchant.service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiKeyServiceImpl implements ApiKeyService {
    private final ApiKeyRepository apiKeyRepository;
    private final MerchantRepository merchantRepository;
    @Override
    public String generateApiKey(UUID merchantId, ApiKeyRequest apiKey) {
       //check if the merchantId is valid and exists in the database
        //if valid, generate a new API key and save it to the database
        //return the generated API key
        Merchant merchant =merchantRepository.findById(merchantId).orElseThrow(() -> new ResourceNotFoundException("Merchant", merchantId));
            // Generate and save the API key
        String keyId = "_rzp_" + UUID.randomUUID();
        String keySecret = UUID.randomUUID().toString();
        ApiKey newApiKey = ApiKey.builder()
                    .keyId(keyId)
                    .keySecretHash(keySecret)
                    .merchant(merchant)
                .environment(apiKey.environment())
                    .build();
            apiKeyRepository.save(newApiKey);
            return newApiKey.getKeyId();
    }
}
