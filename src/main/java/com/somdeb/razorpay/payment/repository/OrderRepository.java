package com.somdeb.razorpay.payment.repository;

import com.somdeb.razorpay.payment.entity.OrderRecord;
import com.somdeb.razorpay.payment.entity.Payment;
import jakarta.persistence.LockModeType;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderRecord, UUID> {
    boolean existsByReceiptAndMerchantId(String receipt, UUID merchantId);

    Optional<OrderRecord> findByIdAndMerchantId(UUID orderId, UUID merchantId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OrderRecord o WHERE o.id = :uuid AND o.merchantId = :merchantId")
    Optional<OrderRecord> findByIdAndMerchantIdForUpdate(@NotNull(message = "order id can not be null") UUID uuid, UUID merchantId);
}
