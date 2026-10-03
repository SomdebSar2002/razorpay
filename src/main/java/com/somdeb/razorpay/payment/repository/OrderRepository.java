package com.somdeb.razorpay.payment.repository;

import com.somdeb.razorpay.payment.entity.OrderRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderRecord, UUID> {
    boolean existsByReceiptAndMerchantId(String receipt, UUID merchantId);
}
