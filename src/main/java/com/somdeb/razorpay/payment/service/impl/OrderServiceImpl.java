package com.somdeb.razorpay.payment.service.impl;

import com.somdeb.razorpay.common.enums.OrderStatus;
import com.somdeb.razorpay.common.exception.DuplicateResourceException;
import com.somdeb.razorpay.payment.dto.request.OrderRequest;
import com.somdeb.razorpay.payment.dto.response.OrderResponse;
import com.somdeb.razorpay.payment.entity.OrderRecord;
import com.somdeb.razorpay.payment.repository.OrderRepository;
import com.somdeb.razorpay.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    @Value("${razorpay.order.default-order-expiry-time:30}")
    private long defaultOrderExpiryTime;
    @Override
    @Transactional
    public OrderResponse createOrder(UUID merchantId, OrderRequest request) {
        if(request.receipt()!= null && orderRepository.existsByReceiptAndMerchantId(request.receipt(), merchantId)) {
            throw new DuplicateResourceException("DUPLICATE_RECEIPT_ID", "Order with the same receipt ID already exists for this merchant");

        }
        OrderRecord order = OrderRecord.builder()
                .merchantId(merchantId)
                .amount(request.amount())
                .receipt(request.receipt())
                .gracePeriodExpiresAt(request.gracePeriod() != null ? request.gracePeriod() : LocalDateTime.now().plusMinutes(defaultOrderExpiryTime))
                .build();
        order = orderRepository.save(order);
        return OrderResponse.builder()
                .id(order.getId())
                .merchantId(order.getMerchantId())
                .amount(order.getAmount())
                .receipt(order.getReceipt())
                .notes(order.getNotes())
                .status(OrderStatus.CREATED)
                .createdAt(null)
                .expiresAt(order.getGracePeriodExpiresAt())
                .build();
    }


}
