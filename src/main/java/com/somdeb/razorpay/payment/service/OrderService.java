package com.somdeb.razorpay.payment.service;

import com.somdeb.razorpay.payment.dto.request.OrderRequest;
import com.somdeb.razorpay.payment.dto.response.OrderResponse;
import jakarta.validation.Valid;

import java.util.UUID;

public interface OrderService {
    OrderResponse createOrder(UUID merchantId, OrderRequest request);
}
