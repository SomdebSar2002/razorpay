package com.somdeb.razorpay.operations.repository;

import com.somdeb.razorpay.operations.entity.SettlementPayment;
import com.somdeb.razorpay.operations.entity.SettlementPaymentId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettlementPaymentRepository extends JpaRepository<SettlementPayment, SettlementPaymentId> {

}
