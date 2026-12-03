package com.somdeb.razorpay.operations.settlemnt;

import com.somdeb.razorpay.merchant.api.MerchantLookupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Component
@Slf4j
@RequiredArgsConstructor
public class SettlementEngine {
    private final MerchantLookupService merchantLookupService;
    private final SettlementTransactionExecutor settlementTransactionExecutor;

    @Scheduled(cron = "${app.settlement.engine.cron:0 0 0 * * *}")
    public void runSettlement() {
        log.info("Running settlement engine");
        run();
    }
    public void run(){
        List<UUID> merchantIds = merchantLookupService.listActiveMerchantIds();
        log.info("Processing settlement for {} merchants", merchantIds.size());
        try(ExecutorService executorService= Executors.newVirtualThreadPerTaskExecutor()){
            List<Future<?>> futures  = new ArrayList<>();
            for(UUID merchantId: merchantIds) {
                futures.add(executorService.submit(()->{
                    settlementTransactionExecutor.executeSettlementForMerchant(merchantId, LocalDate.now());
                }));
            }
            for(Future<?> future: futures) {
                try {
                    future.get();
                } catch (InterruptedException | ExecutionException e) {
                    log.error("Error processing settlement for a merchant", e);
                    throw new RuntimeException(e);
                }
            }
            log.info("Settlement engine completed for {} merchants", merchantIds.size());
        }
    }
}
