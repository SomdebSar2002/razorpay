package com.somdeb.razorpay.payment.repository;

import com.somdeb.razorpay.payment.entity.OrderRecord;
import com.somdeb.razorpay.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderRecord, UUID> {
    boolean existsByReceiptAndMerchantId(String receipt, UUID merchantId);

    Optional<OrderRecord> findByIdAndMerchantId(UUID orderId, UUID merchantId);

    List<Payment> findByOrder_Id(OrderRecord order);
}
