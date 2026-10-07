package com.somdeb.razorpay.Vault.dto.request;

import com.somdeb.razorpay.Vault.validation.ExpiryYear;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.LuhnCheck;

import java.util.UUID;

public record TokenizeRequest(

        @NotBlank(message = "PAN can not be null or empty")
        @LuhnCheck(message = "PAN is not valid")
        @Pattern(regexp = "^[0-9]{16}$", message = "PAN must be 16 digits")
        String pan,
        @NotNull(message = "CVV can not be null")
        @Pattern(regexp = "^[0-9]{3}$", message = "CVV must be 3 digits")
        String cvv,
        @Min(value = 1, message = "Expiry month must be between 1 and 12")
        @Max(value = 12, message = "Expiry month must be between 1 and 12")
        Integer expiryMonth,
        @NotNull(message = "Expiry year can not be null")
        @ExpiryYear(message = "Expiry year must be a valid future year")
        Integer expiryYear,
        @NotNull(message = "Customer ID can not be null")
        UUID customerId,
        @Size(min=3,message="Card holder name must be at least 3 characters long")
        String cardHolderName
) {
}
