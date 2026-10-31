package com.somdeb.razorpay.payment.controller;

import com.somdeb.razorpay.merchant.security.MerchantContext;
import com.somdeb.razorpay.payment.dto.request.OrderRequest;
import com.somdeb.razorpay.payment.dto.response.OrderResponse;
import com.somdeb.razorpay.payment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final MerchantContext merchantContext;
    private final OrderService orderService;
    @PostMapping("/create")
    public ResponseEntity<OrderResponse> createOrder(@RequestBody @Valid OrderRequest request) {
        // Logic to create an order
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(merchantContext.getMerchantId(), request));
    }
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable UUID orderId) {
        return ResponseEntity.status(HttpStatus.OK).body(orderService.getById(merchantContext.getMerchantId(), orderId));
    }
}
