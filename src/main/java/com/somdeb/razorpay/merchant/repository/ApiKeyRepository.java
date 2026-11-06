package com.somdeb.razorpay.merchant.repository;

import com.somdeb.razorpay.merchant.entity.ApiKey;
import com.somdeb.razorpay.merchant.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {
    List<ApiKey> findByMerchant_Id(UUID merchantId);

    Optional<ApiKey> findByIdAndMerchant_Id(UUID apiKeyId, UUID merchantId);

    Optional<ApiKey> getApiKeyByKeyId(String keyId);

    Optional<ApiKey> findByKeyId(String keyId);
}
