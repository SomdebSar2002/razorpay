package com.somdeb.razorpay.merchant.controller;

import com.somdeb.razorpay.merchant.dto.request.ApiKeyRequest;
import com.somdeb.razorpay.merchant.entity.ApiKey;
import com.somdeb.razorpay.merchant.service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@Controller
@RequestMapping("/v1/merchants/{merchantId}/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {
  private final ApiKeyService apiKeyService;
  @PostMapping("/generate")
    public ResponseEntity<String> generateApiKey(@PathVariable UUID merchantId, @RequestBody ApiKeyRequest apiKey) {
        return ResponseEntity.status(HttpStatus.CREATED).body(apiKeyService.generateApiKey(merchantId, apiKey));

    }
}
