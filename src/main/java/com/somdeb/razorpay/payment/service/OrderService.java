package com.somdeb.razorpay.payment.service;

import com.somdeb.razorpay.payment.dto.request.OrderRequest;
import com.somdeb.razorpay.payment.dto.response.OrderResponse;
import com.somdeb.razorpay.payment.dto.response.PaymentResponse;
import com.somdeb.razorpay.payment.entity.Payment;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponse createOrder(UUID merchantId, OrderRequest request);

    OrderResponse getById(UUID merchantId, UUID orderId);

    OrderResponse cancel(UUID merchantId, UUID orderId);

    List<PaymentResponse> listPayments(UUID merchantId, UUID orderId);
}
