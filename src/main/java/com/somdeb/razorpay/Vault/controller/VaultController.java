package com.somdeb.razorpay.Vault.controller;

import com.somdeb.razorpay.Vault.dto.request.TokenizeRequest;
import com.somdeb.razorpay.Vault.dto.response.TokenizeResponse;
import com.somdeb.razorpay.Vault.service.VaultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/vault")
@RequiredArgsConstructor
public class VaultController {
    private final UUID merchantId = UUID.fromString("aca11547-d67b-4492-953a-e05d89135f9d");
    private  final VaultService vaultService;
    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeResponse> tokenize(@RequestBody @Valid TokenizeRequest tokenizeRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vaultService.tokenize(merchantId, tokenizeRequest));
    }
}
