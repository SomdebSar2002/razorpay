package com.somdeb.razorpay.merchant.service.impl;

import com.somdeb.razorpay.common.dto.WebhookTarget;
import com.somdeb.razorpay.common.exception.ResourceNotFoundException;
import com.somdeb.razorpay.common.util.RandomizerUtil;
import com.somdeb.razorpay.merchant.api.MerchantWebhookApi;
import com.somdeb.razorpay.merchant.dto.request.UpdateWebhookConfigRequest;
import com.somdeb.razorpay.merchant.dto.response.WebhookConfigResponse;
import com.somdeb.razorpay.merchant.entity.Merchant;
import com.somdeb.razorpay.merchant.entity.MerchantWebhookConfig;
import com.somdeb.razorpay.merchant.mapper.WebhookConfigMapper;
import com.somdeb.razorpay.merchant.repository.MerchantRepository;
import com.somdeb.razorpay.merchant.repository.WebhookConfigRepository;
import com.somdeb.razorpay.merchant.service.WebhookConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookConfigServiceImpl implements WebhookConfigService, MerchantWebhookApi {

    private final WebhookConfigRepository webhookConfigRepository;
    private final MerchantRepository merchantRepository;
    private final BytesEncryptor bytesEncryptor;
    private final WebhookConfigMapper webhookConfigMapper;
    @Override
    public WebhookConfigResponse createWebhookConfig(UUID merchantId, UpdateWebhookConfigRequest webhookConfigRequest) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant", merchantId));
        String rawSecret = RandomizerUtil.randombase64(32);
        byte [] rawSecretBytes = rawSecret.getBytes(StandardCharsets.UTF_8);
        String encryptedSecret = Base64.getEncoder().encodeToString(bytesEncryptor.encrypt(rawSecretBytes));
        MerchantWebhookConfig webhookConfig = MerchantWebhookConfig.builder()
                .merchant(merchant)
                .targetUrl(webhookConfigRequest.targetUrl())
                .webhookSecret(encryptedSecret)
                .eventType(webhookConfigRequest.eventType())
                .enabled(true)
                .build();
        webhookConfig = webhookConfigRepository.save(webhookConfig);
        return webhookConfigMapper.toResponse(webhookConfig, rawSecret);
    }

    @Override
    public List<WebhookConfigResponse> getAllWebhookConfigs(UUID merchantId) {
        return webhookConfigRepository.findByMerchant_Id(merchantId).stream()
                .map(webhookConfig -> webhookConfigMapper.toResponse(webhookConfig, null))
                .toList();
    }

    @Override
    public WebhookConfigResponse getWebhookConfigById(UUID merchantId, UUID id) {
        MerchantWebhookConfig webhookConfig = requiredOwnedConfig(merchantId,id);
        return webhookConfigMapper.toResponse(webhookConfig, null);
    }

    @Override
    public WebhookConfigResponse updateWebhookConfig(UUID merchantId, UUID id, UpdateWebhookConfigRequest webhookConfigRequest) {
        MerchantWebhookConfig webhookConfig = requiredOwnedConfig(merchantId,id);

        webhookConfig.setTargetUrl(webhookConfigRequest.targetUrl());
        webhookConfig.setEventType(webhookConfigRequest.eventType());
        webhookConfig = webhookConfigRepository.save(webhookConfig);
        log.info("Updated webhook config with id {} for merchant {}", id, merchantId);
        return webhookConfigMapper.toResponse(webhookConfig, null);
    }

    @Override
    public void deleteWebhookConfig(UUID merchantId, UUID id) {
        MerchantWebhookConfig webhookConfig = requiredOwnedConfig(merchantId,id);
        webhookConfigRepository.delete(webhookConfig);
        log.info("Deleted webhook config with id {} for merchant {}", id, merchantId);
    }
    private MerchantWebhookConfig requiredOwnedConfig(UUID merchantId, UUID configId)
    {
        MerchantWebhookConfig webhookConfig = webhookConfigRepository.findByMerchant_IdAndId(merchantId, configId)
                .orElseThrow(() -> new ResourceNotFoundException("WebhookConfig", configId));
        if(!webhookConfig.getMerchant().getId().equals(merchantId)) {
            throw new ResourceNotFoundException("WebhookConfig", configId);
        }
        return webhookConfig;
    }
    public List<WebhookTarget> getActiveConfigsForEvent(UUID merchantId, String eventType){
        return webhookConfigRepository.findByMerchant_IdAndEnabledTrue(merchantId).stream()
                .filter(config -> config.isSubscribedToEvent(eventType))
                .map(config -> {
                    byte[] cryptedSecret = Base64.getDecoder().decode(config.getWebhookSecret());
                    byte[] decryptedSecret = (byte[]) bytesEncryptor.decrypt(cryptedSecret);
                    return new WebhookTarget(
                            config.getId(),
                            config.getTargetUrl(),
                            new String(decryptedSecret, StandardCharsets.UTF_8)
                    );
                })
                .toList();
    }
}
