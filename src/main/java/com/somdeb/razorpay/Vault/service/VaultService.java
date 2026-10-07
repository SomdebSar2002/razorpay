package com.somdeb.razorpay.Vault.service;

import com.somdeb.razorpay.Vault.dto.request.TokenizeRequest;
import com.somdeb.razorpay.Vault.dto.response.TokenizeResponse;
import com.somdeb.razorpay.common.entity.Money;
import com.somdeb.razorpay.merchant.entity.Merchant;
import com.somdeb.razorpay.payment.processor.dto.response.PaymentProcessorResponse;

import java.util.Map;
import java.util.UUID;

public interface VaultService {
    TokenizeResponse tokenize(UUID merchant, TokenizeRequest tokenizeRequest);


    PaymentProcessorResponse charge(UUID uuid, Money amount, String token, Map<String, Object> methodDetails);
}
