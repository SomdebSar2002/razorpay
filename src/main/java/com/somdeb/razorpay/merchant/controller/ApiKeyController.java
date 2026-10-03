package com.somdeb.razorpay.merchant.controller;

import com.somdeb.razorpay.merchant.dto.request.ApiKeyRequest;
import com.somdeb.razorpay.merchant.dto.response.ApiKeyResponse;
import com.somdeb.razorpay.merchant.entity.ApiKey;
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
@RequestMapping("/v1/merchants/{merchantId}/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {
  private final ApiKeyService apiKeyService;
  @PostMapping("/generate")
    public ResponseEntity<ApiKeyResponse> generateApiKey(@PathVariable UUID merchantId, @RequestBody @Valid ApiKeyRequest apiKey) {
        return ResponseEntity.status(HttpStatus.CREATED).body(apiKeyService.generateApiKey(merchantId, apiKey));
    }
    @GetMapping()
    public ResponseEntity<List<ApiKeyResponse>> getApiKeys(@PathVariable UUID merchantId) {
        return ResponseEntity.ok(apiKeyService.getApiKeys(merchantId));
    }
    @PostMapping("/{apiKeyId}/rotate")
    public ResponseEntity<ApiKeyResponse> rotateApiKey(@PathVariable UUID merchantId, @PathVariable UUID apiKeyId) {
        return ResponseEntity.ok(apiKeyService.rotateApiKey(merchantId, apiKeyId));
    }
    @DeleteMapping("/{apiKeyId}")
    public ResponseEntity<Void> disableApiKey(@PathVariable UUID merchantId, @PathVariable UUID apiKeyId) {
        apiKeyService.disableApiKey(merchantId, apiKeyId);
        return ResponseEntity.noContent().build();
    }

}
