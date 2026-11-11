package com.somdeb.razorpay.payment.dto.request;

import com.somdeb.razorpay.common.entity.Money;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Builder
public record OrderRequest(
        Money amount,
        String receipt,//order-id (known to merchant)
        Map<String,Object> notes,
        LocalDateTime expiresAt,
        LocalDateTime gracePeriod,
        @Valid
        CustomerDetails customerDetails
) {
    public record CustomerDetails(
            @Size(max = 100, message = "Name must not exceed 100 characters")
            String name,
            @Email(message = "Invalid email format")
            @Size(max = 200)
            String email,
            @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
            String phone) {
    }
}
