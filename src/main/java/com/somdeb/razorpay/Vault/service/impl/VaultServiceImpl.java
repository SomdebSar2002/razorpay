package com.somdeb.razorpay.Vault.service.impl;

import com.somdeb.razorpay.Vault.config.VaultEncryptionConfig;
import com.somdeb.razorpay.Vault.dto.request.TokenizeRequest;
import com.somdeb.razorpay.Vault.dto.response.TokenizeResponse;
import com.somdeb.razorpay.Vault.entity.CardToken;
import com.somdeb.razorpay.Vault.entity.VaultCard;
import com.somdeb.razorpay.Vault.repository.CardTokenRepository;
import com.somdeb.razorpay.Vault.repository.VaultCardRepository;
import com.somdeb.razorpay.Vault.service.VaultService;
import com.somdeb.razorpay.common.entity.Money;
import com.somdeb.razorpay.common.enums.CardBrand;
import com.somdeb.razorpay.common.enums.PaymentMethod;
import com.somdeb.razorpay.common.util.RandomizerUtil;
import com.somdeb.razorpay.merchant.entity.Merchant;
import com.somdeb.razorpay.payment.processor.PaymentProcessorRouter;
import com.somdeb.razorpay.payment.processor.dto.request.PaymentProcessorRequest;
import com.somdeb.razorpay.payment.processor.dto.response.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class VaultServiceImpl implements VaultService {
    private final VaultCardRepository vaultCardRepository;
    private final BytesEncryptor dekEncryptor;
    private final CardTokenRepository cardTokenRepository;
    private final RandomizerUtil randomizerUtil;
    private final PaymentProcessorRouter paymentProcessorRouter;
    @Override
    @Transactional
    public TokenizeResponse tokenize(UUID merchant, TokenizeRequest tokenizeRequest) {
        String last4 = tokenizeRequest.pan().substring(tokenizeRequest.pan().length() - 4);
        String bin = tokenizeRequest.pan().substring(0, 6);
        CardBrand cardBrand  =detectBrand(tokenizeRequest.pan());
        byte[] dek = KeyGenerators.secureRandom(16).generateKey();
        byte[] encryptedPan = VaultEncryptionConfig.panEncryptor(dek).encrypt(tokenizeRequest.pan().getBytes(StandardCharsets.UTF_8));
        byte[] encryptedDek = dekEncryptor.encrypt(dek);
        VaultCard vaultCard = vaultCardRepository.save(VaultCard.builder()
                .encryptedPan(encryptedPan)
                .encryptedDek(encryptedDek)
                .lastFour(last4)
                .bin(bin)
                .brand(cardBrand)
                .build());
        String token = "token_" + randomizerUtil.randombase64(16);
        cardTokenRepository.save(com.somdeb.razorpay.Vault.entity.CardToken.builder()
                .token(token)
                .vaultCard(vaultCard)
                        .customer(tokenizeRequest.customerId())
                        .merchant(merchant)
                .build());
        return new TokenizeResponse(token, last4, cardBrand, tokenizeRequest.expiryMonth(),tokenizeRequest.expiryYear());
    }

    @Override
    public PaymentProcessorResponse charge(UUID paymentId, Money amount, String token, Map<String, Object> methodDetails) {
        CardToken cardToken = cardTokenRepository.findByTokenAndRevokedAtIsNull(token).orElseThrow(() -> new IllegalArgumentException("Invalid or revoked token: " + token));
        VaultCard vaultCard = cardToken.getVaultCard();
        byte[] panBytes = null;
        try{
            byte[] dek = dekEncryptor.decrypt(vaultCard.getEncryptedDek());
            panBytes = VaultEncryptionConfig.panEncryptor(dek).decrypt(dek);
            String pan = new String(panBytes, StandardCharsets.UTF_8);
            PaymentProcessorRequest request = PaymentProcessorRequest.card(paymentId, PaymentMethod.CARD, amount, pan, methodDetails.get("expiry").toString(), methodDetails);
            PaymentProcessorResponse response = paymentProcessorRouter.charge(request);
            log.info("Charge token registered: {}****", token.substring(0, 6));
            return response;
        }
        catch (Exception e){
            log.error("Error during charge: {}", e.getMessage(), e);
            return new PaymentProcessorResponse.Failure("CHARGE_ERROR", "Error during charge: " + e.getMessage());
        }
        finally{
            if(panBytes != null){
                Arrays.fill(panBytes, (byte) 0);
            }
        }
    }

    private CardBrand detectBrand(String pan) {
        if (pan.startsWith("4")) {
            return CardBrand.VISA;
        } else if (pan.startsWith("5")) {
            return CardBrand.MASTERCARD;
        } else if (pan.startsWith("3")) {
            return CardBrand.AMEX;
        } else if (pan.startsWith("6")) {
            return CardBrand.DISCOVER;
        } else {
            throw new IllegalArgumentException("Unsupported card brand for pan: " + pan);
        }
    }

}
