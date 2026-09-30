package com.somdeb.razorpay.merchant.dto.response;

import lombok.Builder;

@Builder
public record ApiKeyResponse(
    String id,
    String entity,
    String key_id,
    String key_secret,
    String created_at
) {
}
