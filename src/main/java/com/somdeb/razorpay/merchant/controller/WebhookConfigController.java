package com.somdeb.razorpay.merchant.controller;

import com.somdeb.razorpay.merchant.dto.request.UpdateWebhookConfigRequest;
import com.somdeb.razorpay.merchant.dto.response.WebhookConfigResponse;
import com.somdeb.razorpay.merchant.security.MerchantContext;
import com.somdeb.razorpay.merchant.service.WebhookConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/merchants/webhooks")
@RequiredArgsConstructor
public class WebhookConfigController {
    private final MerchantContext merchantContext;
    private final WebhookConfigService webhookConfigService;
    @PostMapping
        public ResponseEntity<WebhookConfigResponse> createWebhookConfig(@Valid @RequestBody UpdateWebhookConfigRequest webhookConfigRequest) {
            // Implement the logic to create a webhook configuration
            return ResponseEntity.ok(webhookConfigService.createWebhookConfig(merchantContext.getMerchantId(), webhookConfigRequest));
        }
        @GetMapping("/{id}")
        public ResponseEntity<WebhookConfigResponse> getWebhookConfigById(@PathVariable("id") UUID id) {
            // Implement the logic to retrieve a webhook configuration by ID
            return ResponseEntity.ok(webhookConfigService.getWebhookConfigById(merchantContext.getMerchantId(), id));
        }
        @GetMapping
        public ResponseEntity<List<WebhookConfigResponse>> getAllWebhookConfigs() {
            // Implement the logic to retrieve all webhook configurations for the merchant
            return ResponseEntity.ok(webhookConfigService.getAllWebhookConfigs(merchantContext.getMerchantId()));
        }
        @PutMapping("/{id}")
        public ResponseEntity<WebhookConfigResponse> updateWebhookConfig(@PathVariable("id") UUID id, @Valid @RequestBody UpdateWebhookConfigRequest webhookConfigRequest) {
            // Implement the logic to update a webhook configuration
            return ResponseEntity.ok(webhookConfigService.updateWebhookConfig(merchantContext.getMerchantId(), id, webhookConfigRequest));
        }
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteWebhookConfig(@PathVariable("id") UUID id) {
            // Implement the logic to delete a webhook configuration
            webhookConfigService.deleteWebhookConfig(merchantContext.getMerchantId(), id);
            return ResponseEntity.noContent().build();
        }

}
