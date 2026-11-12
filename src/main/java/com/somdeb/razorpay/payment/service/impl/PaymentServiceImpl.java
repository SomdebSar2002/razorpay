package com.somdeb.razorpay.payment.service.impl;

import com.somdeb.razorpay.common.enums.EventAggregateType;
import com.somdeb.razorpay.common.enums.OrderStatus;
import com.somdeb.razorpay.common.enums.PaymentEventType;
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
import com.somdeb.razorpay.payment.mapper.PaymentMapper;
import com.somdeb.razorpay.payment.outbox.OutboxEventPublisher;
import com.somdeb.razorpay.payment.repository.OrderRepository;
import com.somdeb.razorpay.payment.repository.PaymentRepository;
import com.somdeb.razorpay.payment.service.PaymentService;
import com.somdeb.razorpay.payment.statemachine.PaymentTransitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMapper paymentMapper;
    private final PaymentTransitionService paymentTransitionService;
    private final OutboxEventPublisher eventPublisher;
    @Override
    @Transactional
    public PaymentResponse initiatePayment(UUID merchantId, InitiatePaymentRequest request) {
        OrderRecord orderRecord = orderRepository.findByIdAndMerchantIdForUpdate(request.orderId(), merchantId)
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
                .idempotencyKey(UUID.randomUUID().toString())
                .method(request.methods())
                .methodDetails(request.methodDetails())
                .build();
        payment = paymentRepository.save(payment);
        PaymentRequest paymentRequest = new PaymentRequest(payment.getId(), request.orderId(), merchantId, orderRecord.getAmount(), request.methods(), request.methodDetails());
        paymentTransitionService.transition(payment, PaymentEventType.AUTHORIZE_ATTEMPT);
        PaymentResult paymentResult = paymentGatewayRouter.initiate(paymentRequest);
        switch(paymentResult)
        {
            case PaymentResult.Pending  pending -> {
                orderRecord.setProcessorReference(pending.processorReference());
            }
            case PaymentResult.Failure failure -> {
                paymentTransitionService.transition(payment, PaymentEventType.AUTHORIZE_FAIL);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
                log.info("Payment initiation failed for paymentId: {} with errorCode: {} and errorDescription: {}", payment.getId(), failure.errorCode(), failure.errorDescription());
            }
            case PaymentResult.Success success -> {
                log.info("Bank will approve {}", payment.getId());
            }
        }
        paymentRepository.save(payment);
        orderRepository.save(orderRecord);
        eventPublisher.publishEvent(
                EventAggregateType.PAYMENT,
                payment.getId(),
                "PAYMENT_INITIATED",
                Map.of(
                        "paymentId", payment.getId().toString(),
                        "orderId", orderRecord.getId().toString(),
                        "merchantId", merchantId.toString(),
                        "amount", payment.getAmount().toString(),
                        "method", payment.getMethod().name(),
                        "status", payment.getStatus().name()
                )

        );
        return paymentMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse capture(UUID merchantId, String paymentId) {
        Payment payment = paymentRepository.findByIdAndMerchantIdForUpdate(paymentId, merchantId).orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));
        paymentTransitionService.transition(payment, PaymentEventType.AUTHORIZE_ATTEMPT);
        PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId);

        if(paymentResult instanceof PaymentResult.Success success) {
            payment.setCapturedAt(LocalDateTime.now());
            paymentTransitionService.transition(payment, PaymentEventType.AUTHORIZE_SUCCESS);
            log.info("Captured payment successfully for paymentId: {}", paymentId);
        }
        else if(paymentResult instanceof PaymentResult.Failure failure) {
            paymentTransitionService.transition(payment, PaymentEventType.AUTHORIZE_FAIL);
            payment.setErrorCode(failure.errorCode());
            payment.setErrorDescription(failure.errorDescription());
            log.info("Payment capture failed for paymentId: {} with errorCode: {} and errorDescription: {}", paymentId, failure.errorCode(), failure.errorDescription());
        }
        paymentRepository.save(payment);
        eventPublisher.publishEvent(
                EventAggregateType.PAYMENT,
                payment.getId(),
                "PAYMENT_STATUS_UPDATED",
                Map.of(
                        "paymentId", payment.getId().toString(),
                        "orderId", payment.getOrder().getId().toString(),
                        "merchantId", merchantId.toString(),
                        "amount", payment.getAmount().toString(),
                        "method", payment.getMethod().name(),
                        "status", payment.getStatus().name()
                )
        );
        return paymentMapper.toPaymentResponse(payment);

    }

    @Override
    @Transactional
    public void resolveAuthorization(UUID paymentId, boolean approved, String bankRef, String errorCode, String errorDescription) {
        Payment payment = paymentRepository.findByIdForUpdate(paymentId).orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));
        if(payment.getStatus() != PaymentStatus.AUTHORIZING)
        {
            throw new BusinessLogicViolationException("PAYMENT_NOT_AUTHORIZING", "Payment is not in authorizing state");
        }
        OrderRecord orderRecord = payment.getOrder();
        if(approved)
        {
            paymentTransitionService.transition(payment, PaymentEventType.AUTHORIZE_SUCCESS);
            payment.setBankReference(bankRef);
            payment.setAuthorizedAt(LocalDateTime.now());
            paymentTransitionService.transition(payment, PaymentEventType.CAPTURE_REQUEST);
            PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId.toString());
            if(paymentResult instanceof PaymentResult.Success success) {
                payment.setCapturedAt(LocalDateTime.now());
                paymentTransitionService.transition(payment, PaymentEventType.CAPTURE_SUCCESS);
                log.info("Captured payment successfully for paymentId: {}", paymentId);
                orderRecord.setOrderStatus(OrderStatus.PAID);
            }
            else if(paymentResult instanceof PaymentResult.Failure failure) {
                paymentTransitionService.transition(payment, PaymentEventType.CAPTURE_FAIL);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
                log.info("Payment capture failed for paymentId: {} with errorCode: {} and errorDescription: {}", paymentId, failure.errorCode(), failure.errorDescription());
            }

        }
        else
        {
            paymentTransitionService.transition(payment, PaymentEventType.AUTHORIZE_FAIL);
            payment.setErrorCode(errorCode);
            payment.setErrorDescription(errorDescription);
            log.info("Payment authorization failed for paymentId: {} with errorCode: {} and errorDescription: {}", paymentId, errorCode, errorDescription);
        }
        paymentRepository.save(payment);
        orderRepository.save(orderRecord);
        eventPublisher.publishEvent(
                EventAggregateType.PAYMENT,
                payment.getId(),
                "PAYMENT_STATUS_UPDATED",
                Map.of(
                        "paymentId", payment.getId().toString(),
                        "orderId", orderRecord.getId().toString(),
                        "merchantId", payment.getMerchantId().toString(),
                        "amount", payment.getAmount().toString(),
                        "method", payment.getMethod().name(),
                        "status", payment.getStatus().name()
                )
        );

    }

}
