package com.somdeb.razorpay.merchant.service;

import com.somdeb.razorpay.merchant.dto.request.MerchantRequest;
import com.somdeb.razorpay.merchant.dto.response.MerchantResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


public interface AuthService {
    MerchantResponse signup(MerchantRequest request);
}
