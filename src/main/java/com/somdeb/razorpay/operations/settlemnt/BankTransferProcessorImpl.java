package com.somdeb.razorpay.operations.settlemnt;

import com.somdeb.razorpay.common.entity.Money;
import com.somdeb.razorpay.common.util.RandomizerUtil;
import com.somdeb.razorpay.operations.settlemnt.dto.BankTransferResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;
@Component
@Slf4j
public class BankTransferProcessorImpl implements BankTransferProcessor{
    @Override
    public BankTransferResult initiate(UUID settlementId, UUID merchantId, Money amount, String bankAccountNumber, String ifscCode) {

        String registrationRef = "TXN_"+ RandomizerUtil.randombase64(8);
        log.debug("Initiating bank transfer for settlementId: {}, merchantId: {}, amount: {}, bankAccountNumber: {}, ifscCode: {}, registrationRef: {}",
                settlementId, merchantId, amount, bankAccountNumber, ifscCode, registrationRef);
        return new BankTransferResult(registrationRef);

    }
}
