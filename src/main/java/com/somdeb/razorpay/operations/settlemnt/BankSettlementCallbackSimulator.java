package com.somdeb.razorpay.operations.settlemnt;

import com.somdeb.razorpay.common.enums.SettlementStatus;
import com.somdeb.razorpay.common.util.RandomizerUtil;
import com.somdeb.razorpay.operations.entity.Settlement;
import com.somdeb.razorpay.operations.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BankSettlementCallbackSimulator {
    private final SettlementRepository settlementRepository;
    private final SettlementTransactionExecutor settlementTransactionExecutor;

    @Scheduled(fixedDelayString = "5000")
    public void simulateCallback() {
      List<Settlement> settlements = settlementRepository.findByStatus(SettlementStatus.TRANSFER_PENDING);
      if(settlements.isEmpty()) return;
      for(Settlement settlement: settlements) {
          simulateCallback(settlement);
      }
    }
    private void simulateCallback(Settlement settlement) {
        log.info("Simulating callback for settlement {}", settlement.getId());
        String utrNumber = "UTR"+ RandomizerUtil.randombase64(8);
        settlementTransactionExecutor.resolveTransfer(settlement, utrNumber, null, null);

    }

}
