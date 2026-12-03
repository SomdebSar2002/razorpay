package com.somdeb.razorpay.operations.settlemnt;

import com.somdeb.razorpay.common.dto.SettlementBankDetails;
import com.somdeb.razorpay.common.entity.Money;
import com.somdeb.razorpay.operations.settlemnt.dto.BankTransferResult;

import java.util.UUID;

public interface BankTransferProcessor {

    BankTransferResult initiate(UUID settlementId, UUID merchantId, Money amount, String bankAccountNumber, String ifscCode);

}
