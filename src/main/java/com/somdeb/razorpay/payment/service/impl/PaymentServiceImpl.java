package com.somdeb.razorpay.payment.service.impl;

import com.somdeb.razorpay.common.enums.OrderStatus;
import com.somdeb.razorpay.common.enums.PaymentStatus;
import com.somdeb.razorpay.common.exception.BusinessLogicViolationException;
import com.somdeb.razorpay.common.exception.ResourceNotFoundException;
import com.somdeb.razorpay.payment.dto.request.InitiatePaymentRequest;
import com.somdeb.razorpay.payment.dto.response.PaymentResponse;
import com.somdeb.razorpay.payment.entity.OrderRecord;
import com.somdeb.razorpay.payment.entity.Payment;
import com.somdeb.razorpay.payment.gateway.PaymentGatewayRouter;
import com.somdeb.razorpay.payment.gateway.dto.request.PaymentRequest;
import com.somdeb.razorpay.payment.gateway.dto.response.PaymentResult;
import com.somdeb.razorpay.payment.repository.OrderRepository;
import com.somdeb.razorpay.payment.repository.PaymentRepository;
import com.somdeb.razorpay.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    @Override
    @Transactional
    public PaymentResponse initiatePayment(UUID merchantId, InitiatePaymentRequest request) {
        OrderRecord orderRecord = orderRepository.findByIdAndMerchantId(request.orderId(), merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", request.orderId()));
        if(orderRecord.getOrderStatus() == OrderStatus.CANCELLED || orderRecord.getOrderStatus() == OrderStatus.ATTEMPTED) {
            throw new BusinessLogicViolationException("ORDER_NOT_PAYABLE", "Order cannot accept payment in status " + orderRecord.getOrderStatus());
        }
        orderRecord.setOrderStatus(OrderStatus.ATTEMPTED);
        orderRecord.setAttempts(orderRecord.getAttempts() + 1);
        Payment payment = Payment.builder()
                .amount(orderRecord.getAmount())
                .merchantId(merchantId)
                .order(orderRecord)
                .status(PaymentStatus.CREATED)
                .method(request.methods())
                .methodDetails(request.methodDetails())
                .build();
        payment = paymentRepository.save(payment);
        PaymentRequest paymentRequest = new PaymentRequest(payment.getId(), request.orderId(), merchantId, orderRecord.getAmount(), request.methods(), request.methodDetails());
        PaymentResult paymentResult = paymentGatewayRouter.initiate(paymentRequest);
        switch(paymentResult)
        {
            case PaymentResult.Pending  pending -> {
                orderRecord.setProcessorReference(pending.processorReference());
            }
            case PaymentResult.Failure failure -> {

            }
            case PaymentResult.Success success -> {

            }
        }
        orderRepository.save(orderRecord);

        return null;
    }
}
