package com.somdeb.razorpay.merchant.controller;

import com.somdeb.razorpay.merchant.dto.request.ApiKeyRequest;
import com.somdeb.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.somdeb.razorpay.merchant.dto.response.ApiKeyResponse;
import com.somdeb.razorpay.merchant.entity.ApiKey;
import com.somdeb.razorpay.merchant.security.MerchantContext;
import com.somdeb.razorpay.merchant.service.ApiKeyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/v1/merchants/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {
  private final ApiKeyService apiKeyService;
  private final MerchantContext merchantContext;
  @PostMapping("/generate")
    public ResponseEntity<ApiKeyCreateResponse> generateApiKey(@RequestBody @Valid ApiKeyRequest apiKey) {
        return ResponseEntity.status(HttpStatus.CREATED).body(apiKeyService.generateApiKey(merchantContext.getMerchantId(), apiKey));
    }
    @GetMapping()
    public ResponseEntity<List<ApiKeyResponse>> getApiKeys() {
        return ResponseEntity.ok(apiKeyService.getApiKeys(merchantContext.getMerchantId()));
    }
    @PostMapping("/{apiKeyId}/rotate")
    public ResponseEntity<ApiKeyCreateResponse> rotateApiKey(@PathVariable UUID apiKeyId) {
        return ResponseEntity.ok(apiKeyService.rotateApiKey(merchantContext.getMerchantId(), apiKeyId));
    }
    @DeleteMapping("/{apiKeyId}")
    public ResponseEntity<Void> disableApiKey(@PathVariable UUID apiKeyId) {
        apiKeyService.disableApiKey(merchantContext.getMerchantId(), apiKeyId);
        return ResponseEntity.noContent().build();
    }

}
