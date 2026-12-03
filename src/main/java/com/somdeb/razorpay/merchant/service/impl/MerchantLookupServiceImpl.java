package com.somdeb.razorpay.merchant.service.impl;

import com.somdeb.razorpay.common.dto.SettlementBankDetails;
import com.somdeb.razorpay.common.dto.WebhookTarget;
import com.somdeb.razorpay.common.enums.MerchantStatus;
import com.somdeb.razorpay.common.exception.ResourceNotFoundException;
import com.somdeb.razorpay.merchant.api.MerchantLookupService;
import com.somdeb.razorpay.merchant.entity.Merchant;
import com.somdeb.razorpay.merchant.repository.MerchantRepository;
import com.somdeb.razorpay.merchant.repository.WebhookConfigRepository;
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
public class MerchantLookupServiceImpl implements MerchantLookupService {
    private final WebhookConfigRepository webhookConfigRepository;
    private final MerchantRepository merchantRepository;
    private final BytesEncryptor bytesEncryptor;
    @Override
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

    @Override
    public List<UUID> listActiveMerchantIds() {
        return merchantRepository.findByStatus(MerchantStatus.ACTIVE).stream()
                .map(Merchant::getId)
                .toList();
    }

    @Override
    public SettlementBankDetails getSettlementBankDetails(UUID merchantId) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant",merchantId));

        return new SettlementBankDetails(
                merchant.getSettlementBankAccount(),
                merchant.getSettlementIfsc(),
                merchant.getSettlementAccountHolderName()
        );
    }
}
