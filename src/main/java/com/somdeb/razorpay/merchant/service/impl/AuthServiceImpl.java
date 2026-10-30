package com.somdeb.razorpay.merchant.service.impl;

import com.somdeb.razorpay.common.enums.BusinessType;
import com.somdeb.razorpay.common.enums.MerchantStatus;
import com.somdeb.razorpay.common.enums.UserRole;
import com.somdeb.razorpay.common.exception.DuplicateResourceException;
import com.somdeb.razorpay.common.exception.ResourceNotFoundException;
import com.somdeb.razorpay.merchant.dto.request.LoginRequest;
import com.somdeb.razorpay.merchant.dto.request.MerchantRequest;
import com.somdeb.razorpay.merchant.dto.response.LoginResponse;
import com.somdeb.razorpay.merchant.dto.response.MerchantResponse;
import com.somdeb.razorpay.merchant.entity.AppUser;
import com.somdeb.razorpay.merchant.entity.Merchant;
import com.somdeb.razorpay.merchant.mapper.MerchantMapper;
import com.somdeb.razorpay.merchant.repository.AppUserRepository;
import com.somdeb.razorpay.merchant.repository.MerchantRepository;
import com.somdeb.razorpay.merchant.security.JwtUtil;
import com.somdeb.razorpay.merchant.service.AuthService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {
    private final MerchantRepository merchantRepository;
    private final AppUserRepository appUserRepository;
    private final JwtUtil jwtUtil;
    private final MerchantMapper merchantMapper;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    @Override
    public MerchantResponse signup(MerchantRequest request) {
        //check if merchant already exists
        //if exists, throw exception
        //if not, create new merchant and return response
        if(merchantRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("MERCHANT_ALREADY_EXISTS","Merchant already exists");
        }
        // Placeholder implementation for creating a new merchant
        Merchant merchant = Merchant.builder()
                .name(request.name())
                .email(request.email())
                .phone(request.phone())
                .status(MerchantStatus.PENDING_KYC)
                .businessName(request.businessName())
                .businessType(request.businessType())
                .build();
        merchant = merchantRepository.save(merchant);

        AppUser appUser = AppUser.builder()
                .merchant(merchant)
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))// In a real application, ensure to hash the password
                .userRole(UserRole.ADMIN)
                .build();
        appUserRepository.save(appUser);
        return MerchantResponse.builder()
                .id(merchant.getId())
                .name(merchant.getName())
                .email(merchant.getEmail())
                .phone(merchant.getPhone())
                .businessName(merchant.getBusinessName())
                .businessType(merchant.getBusinessType())
                .status(merchant.getStatus())
                .build();

    }

    @Override
    public LoginResponse login(LoginRequest request) {
        AppUser appUser = appUserRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found with email: " + request.email()));
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        String token = jwtUtil.generateAccessToken(request.email(), appUser.getMerchant().getId(), appUser.getUserRole().name());
        return new LoginResponse(token);
    }

}
