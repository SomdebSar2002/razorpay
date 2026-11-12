package com.somdeb.razorpay.payment.service.impl;

import com.somdeb.razorpay.common.enums.EventAggregateType;
import com.somdeb.razorpay.common.enums.OrderStatus;
import com.somdeb.razorpay.common.exception.BusinessLogicViolationException;
import com.somdeb.razorpay.common.exception.DuplicateResourceException;
import com.somdeb.razorpay.common.exception.ResourceNotFoundException;
import com.somdeb.razorpay.merchant.service.CustomerService;
import com.somdeb.razorpay.payment.dto.request.OrderRequest;
import com.somdeb.razorpay.payment.dto.response.OrderResponse;
import com.somdeb.razorpay.payment.dto.response.PaymentResponse;
import com.somdeb.razorpay.payment.entity.OrderRecord;
import com.somdeb.razorpay.payment.entity.Payment;
import com.somdeb.razorpay.payment.mapper.OrderMapper;
import com.somdeb.razorpay.payment.mapper.PaymentMapper;
import com.somdeb.razorpay.payment.outbox.OutboxEventPublisher;
import com.somdeb.razorpay.payment.repository.OrderRepository;
import com.somdeb.razorpay.payment.repository.PaymentRepository;
import com.somdeb.razorpay.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final OrderMapper orderMapper;
    private final PaymentMapper paymentMapper;
    private final CustomerService customerService;
    private final OutboxEventPublisher eventPublisher;
    @Value("${razorpay.order.default-order-expiry-time:30}")
    private long defaultOrderExpiryTime;
    @Override
    @Transactional
    public OrderResponse createOrder(UUID merchantId, OrderRequest request) {
        if(request.receipt()!= null && orderRepository.existsByReceiptAndMerchantId(request.receipt(), merchantId)) {
            throw new DuplicateResourceException("DUPLICATE_RECEIPT_ID", "Order with the same receipt ID already exists for this merchant");

        }
        UUID customerId = null;
        if(request.customerDetails()!=null)
        {
            customerId = customerService.findOrCreateCustomer(merchantId, request.customerDetails().name(), request.customerDetails().email(), request.customerDetails().phone());
        }
        OrderRecord order = OrderRecord.builder()
                .merchantId(merchantId)
                .amount(request.amount())
                .receipt(request.receipt())
                .customerId(customerId)
                .notes(request.notes())
                .orderStatus(OrderStatus.CREATED)
                .expiresAt(request.gracePeriod() != null ? request.gracePeriod() : LocalDateTime.now().plusMinutes(defaultOrderExpiryTime))
                .build();
        order = orderRepository.save(order);

        eventPublisher.publishEvent(
                EventAggregateType.ORDER,
                order.getId(),
                "ORDER_CREATED",
                Map.of(
                        "orderId", order.getId().toString(),
                        "merchantId", order.getMerchantId().toString(),
                        "amount", order.getAmount().toString(),
                        "receipt", order.getReceipt(),
                        "customerId", order.getCustomerId() != null ? order.getCustomerId().toString() : null,
                        "notes", order.getNotes(),
                        "status", order.getOrderStatus().name(),
                        "expiresAt", order.getExpiresAt().toString()
                )
        );
        return OrderResponse.builder()
                .id(order.getId())
                .merchantId(order.getMerchantId())
                .amount(order.getAmount())
                .receipt(order.getReceipt())
                .customerId(order.getCustomerId())
                .notes(order.getNotes())
                .status(OrderStatus.CREATED)
                .createdAt(order.getCreatedAt())
                .expiresAt(order.getExpiresAt())
                .build();
    }

    @Override
    public OrderResponse getById(UUID merchantId, UUID orderId) {
        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId, merchantId).orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        return orderMapper.toOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancel(UUID merchantId, UUID orderId) {
        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId, merchantId).orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        if(order.getOrderStatus()== OrderStatus.CANCELLED||order.getOrderStatus()== OrderStatus.CREATED)
        {
            throw new BusinessLogicViolationException("ORDER_CANNOT_BE_CANCELLED","Cannot Cancel Order " + orderId + " is already " + order.getOrderStatus().toString());
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        eventPublisher.publishEvent(
                EventAggregateType.ORDER,
                order.getId(),
                "ORDER_CANCELLED",
                Map.of(
                        "orderId", order.getId().toString(),
                        "merchantId", order.getMerchantId().toString(),
                        "amount", order.getAmount().toString(),
                        "receipt", order.getReceipt(),
                        "customerId", order.getCustomerId() != null ? order.getCustomerId().toString() : null,
                        "notes", order.getNotes(),
                        "status", order.getOrderStatus().name(),
                        "expiresAt", order.getExpiresAt().toString()
                )
        );
        return orderMapper.toOrderResponse(order);
    }

    @Override
    public List<PaymentResponse> listPayments(UUID merchantId, UUID orderId) {
        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId, merchantId).orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        List<Payment> payments = paymentRepository.findByOrder_Id(order);
        return paymentMapper.toPaymentResponseList(payments);
    }



}
