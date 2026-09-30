package com.somdeb.razorpay.merchant.dto.request;

import com.somdeb.razorpay.common.enums.Environment;
import lombok.Builder;

@Builder
public record ApiKeyRequest(
        Environment environment
) {
}
