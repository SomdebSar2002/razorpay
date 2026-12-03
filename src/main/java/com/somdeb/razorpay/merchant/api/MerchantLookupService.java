package com.somdeb.razorpay.merchant.api;

import com.somdeb.razorpay.common.dto.SettlementBankDetails;
import com.somdeb.razorpay.common.dto.WebhookTarget;

import java.util.List;
import java.util.UUID;


public interface MerchantLookupService {
    public List<WebhookTarget> getActiveConfigsForEvent(UUID merchantId, String eventType);
    List<UUID> listActiveMerchantIds();
    SettlementBankDetails getSettlementBankDetails(UUID merchantId);

}
