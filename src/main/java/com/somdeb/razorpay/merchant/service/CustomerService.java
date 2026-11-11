package com.somdeb.razorpay.merchant.service;

import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public interface CustomerService {
    @Transactional
    UUID findOrCreateCustomer(UUID merchantId,String name, String email, String phone);
}
