package com.somdeb.razorpay.Vault.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ExpiryYearValidation implements ConstraintValidator<ExpiryYear, Integer> {

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        int currentYear = java.time.Year.now().getValue();
        return value >= currentYear && value <= currentYear + 20;
    }
}
