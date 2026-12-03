package com.somdeb.razorpay.operations.settlemnt;

import com.somdeb.razorpay.common.dto.SettlementBankDetails;
import com.somdeb.razorpay.common.entity.Money;
import com.somdeb.razorpay.common.enums.EventAggregateType;
import com.somdeb.razorpay.common.enums.SettlementStatus;
import com.somdeb.razorpay.common.exception.ResourceNotFoundException;
import com.somdeb.razorpay.merchant.api.MerchantLookupService;
import com.somdeb.razorpay.operations.entity.Settlement;
import com.somdeb.razorpay.operations.entity.SettlementPayment;
import com.somdeb.razorpay.operations.entity.SettlementPaymentId;
import com.somdeb.razorpay.operations.repository.SettlementPaymentRepository;
import com.somdeb.razorpay.operations.repository.SettlementRepository;
import com.somdeb.razorpay.operations.settlemnt.dto.BankTransferResult;
import com.somdeb.razorpay.payment.api.PaymentLookupService;
import com.somdeb.razorpay.payment.entity.Payment;
import com.somdeb.razorpay.payment.outbox.OutboxEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementTransactionExecutor {

    private final PaymentLookupService paymentLookupService;
    private static final double FEE_RATE = 0.02;// 2% fee rate
    private static final double GST_RATE = 0.18; // 18% GST rate
    private final SettlementRepository settlementRepository;
    private final SettlementPaymentRepository settlementPaymentRepository;
    private final MerchantLookupService merchantLookupService;
    private final BankTransferProcessor bankTransferProcessor;
    private final OutboxEventPublisher outboxEventPublisher;
    @Transactional
    public void executeSettlementForMerchant(UUID merchantId, LocalDate SettlementDate) {
        List<Payment> unsettledPayments = paymentLookupService.findUnsettledPaymentsByMerchantId(merchantId);
        if (unsettledPayments.isEmpty()) {
            return;
        }
        Money gross = unsettledPayments.stream().map(Payment::getAmount).reduce(Money::add).orElseThrow();
        long fee = Math.round(gross.getAmountUnits() * FEE_RATE);
        long gst = Math.round(fee * GST_RATE);
        Money feeAmount = new Money(fee, gross.getCurrency());
        Money gstAmount = new Money(gst, gross.getCurrency());
        Money net = gross.subtract(feeAmount).subtract(gstAmount);
        Settlement settlement = Settlement.builder()
                .merchantId(merchantId)
                .status(SettlementStatus.INITIATED)
                .grossAmount(gross)
                .FeeAmount(feeAmount)
                .gstAmount(gstAmount)
                .netAmount(net)
                .build();
        settlementRepository.save(settlement);
        try{
        List<SettlementPayment> links = new ArrayList<>();
        for (Payment p : unsettledPayments) {
            links.add(SettlementPayment.builder()
                    .id(new SettlementPaymentId(settlement.getId(), p.getId()))
                    .settlement(settlement)
                    .build());
        }
        settlementPaymentRepository.saveAll(links);
        SettlementBankDetails settlementBankDetails = merchantLookupService.getSettlementBankDetails(merchantId);
        BankTransferResult bankTransferResult = bankTransferProcessor.initiate(settlement.getId(), merchantId, net,
                settlementBankDetails.accountNumber(), settlementBankDetails.ifscCode());
        settlement.setStatus(SettlementStatus.TRANSFER_PENDING);
        settlement.setBankReferenceNumber(bankTransferResult.registrationRef());
        settlementRepository.save(settlement);
    }
    catch (Exception e) {
        log.error("Error during settlement for merchantId: {} and settlementId: {}", merchantId, settlement.getId(), e);
        settlement.setStatus(SettlementStatus.FAILED);
        settlementRepository.save(settlement);
        }

    }
    public void resolveTransfer(UUID settlementId, String utrNumber, String errorCode, String errorDescription) {

        Settlement settlement = settlementRepository.findById(settlementId).orElseThrow(() -> new ResourceNotFoundException("Settlement",settlementId));
        if(settlement.getStatus() != SettlementStatus.TRANSFER_PENDING) {
            log.warn("Settlement {} is not in TRANSFER_PENDING state. Current state: {}", settlement.getId(), settlement.getStatus());
            return;
        }
        if(errorCode == null) {
            settlement.setStatus(SettlementStatus.PROCESSED);
            settlement.setProcessedAt(LocalDateTime.now());
            settlementRepository.save(settlement);
            outboxEventPublisher.publishEvent(EventAggregateType.SETTLEMENT, settlementId,
                    "SETTLEMENT_PROCESSED", Map.of(
                            "settlementId", settlement,
                            "merchantId", settlement.getMerchantId(),
                            "status", settlement.getStatus().name(),
                            "settlementAmount", settlement.getNetAmount().getAmountUnits(),
                            "settlementCurrency", settlement.getNetAmount().getCurrency()
                    ));
        } else {
            settlement.setStatus(SettlementStatus.FAILED);
            settlement.setFailueReason(errorDescription);
            settlementRepository.save(settlement);
            log.warn("Settlement failed, settlementId: {}", settlement.getId());
            outboxEventPublisher.publishEvent(EventAggregateType.SETTLEMENT, settlementId,
                    "SETTLEMENT_FAILED", Map.of(
                            "settlementId", settlement,
                            "merchantId", settlement.getMerchantId(),
                            "status", settlement.getStatus().name(),
                            "settlementAmount", settlement.getNetAmount().getAmountUnits(),
                            "settlementCurrency", settlement.getNetAmount().getCurrency()
                    ));
        }
    }

}
