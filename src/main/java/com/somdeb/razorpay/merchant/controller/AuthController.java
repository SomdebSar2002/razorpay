package com.somdeb.razorpay.merchant.controller;

import com.somdeb.razorpay.merchant.dto.request.LoginRequest;
import com.somdeb.razorpay.merchant.dto.request.MerchantRequest;
import com.somdeb.razorpay.merchant.dto.response.LoginResponse;
import com.somdeb.razorpay.merchant.dto.response.MerchantResponse;
import com.somdeb.razorpay.merchant.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    @PostMapping("/signup")
    public ResponseEntity<MerchantResponse> signup(@RequestBody MerchantRequest request) {
        return ResponseEntity.ok(authService.signup(request));
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
