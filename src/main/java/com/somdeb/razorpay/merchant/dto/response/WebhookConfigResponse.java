package com.somdeb.razorpay.merchant.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.UUID;

public record WebhookConfigResponse(
        UUID id,
        String url,
        @JsonIgnore(value = true)
        String secret,
        String eventTypes,
        Boolean active
) {
}
