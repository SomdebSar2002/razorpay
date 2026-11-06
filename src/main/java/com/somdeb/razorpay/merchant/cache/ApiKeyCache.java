package com.somdeb.razorpay.merchant.cache;

import java.util.Optional;

public interface ApiKeyCache {
    Optional<ApiCacheEntry> get(String keyId);

    void put(String keyId, ApiCacheEntry entry);

    void evict(String keyId);
}
