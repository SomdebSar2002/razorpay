package com.somdeb.razorpay.merchant.service.impl;

import com.somdeb.razorpay.common.exception.ResourceNotFoundException;
import com.somdeb.razorpay.merchant.entity.Customer;
import com.somdeb.razorpay.merchant.entity.Merchant;
import com.somdeb.razorpay.merchant.repository.CustomerRepository;
import com.somdeb.razorpay.merchant.repository.MerchantRepository;
import com.somdeb.razorpay.merchant.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private final MerchantRepository merchantRepository;
    @Transactional
    @Override
    public UUID findOrCreateCustomer(UUID merchantId,String name, String email, String phone) {

        return customerRepository.findByMerchant_IdAndEmail(merchantId, email)
                .map(Customer::getId)
                .orElseGet(() -> createCustomer(merchantId, name,email, phone));
    }

    public UUID createCustomer(UUID merchantId, String name, String email, String phone) {
         Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant", merchantId));
        Customer customer = Customer.builder()
                .email(email)
                .name(name)
                .phone(phone)
                .merchant(merchant)
                .build();
        customer = customerRepository.save(customer);
        log.info("Created new customer with id {} for merchant {}", customer.getId(), merchantId);
        return customer.getId();
    }
}
