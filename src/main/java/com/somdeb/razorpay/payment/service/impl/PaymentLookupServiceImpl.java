package com.somdeb.razorpay.payment.service.impl;

import com.somdeb.razorpay.common.enums.PaymentStatus;
import com.somdeb.razorpay.payment.api.PaymentLookupService;
import com.somdeb.razorpay.payment.entity.Payment;
import com.somdeb.razorpay.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentLookupServiceImpl implements PaymentLookupService {

    private final PaymentRepository paymentRepository;
    @Override
    public List<Payment> findUnsettledPaymentsByMerchantId(UUID merchantId) {
        return paymentRepository.findByMerchantIdAndStatus(merchantId, PaymentStatus.CAPTURED);
    }
}
