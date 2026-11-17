package com.somdeb.razorpay.common.dto;

import java.util.UUID;

public record WebhookTarget(
        UUID id,
        String targetUrl,
        String secret
) {
}
