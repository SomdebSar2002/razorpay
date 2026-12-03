package com.somdeb.razorpay.common.dto;

public record SettlementBankDetails(
        String accountNumber,
        String ifscCode,
        String accountHolderName
) {
}
