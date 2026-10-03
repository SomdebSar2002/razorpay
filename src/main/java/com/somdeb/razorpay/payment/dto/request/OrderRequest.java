package com.somdeb.razorpay.payment.dto.request;

import com.somdeb.razorpay.common.entity.Money;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Builder
public record OrderRequest(
        Money amount,
        String receipt,//order-id (known to merchant)
        Map<String,Object> notes,
        LocalDateTime expiresAt,
        LocalDateTime gracePeriod
) {

}
