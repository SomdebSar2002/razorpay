package com.somdeb.razorpay.operations.repository;

import com.somdeb.razorpay.common.enums.SettlementStatus;
import com.somdeb.razorpay.operations.entity.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {
        List<Settlement> findByStatus(SettlementStatus status);
}
