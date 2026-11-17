package com.somdeb.razorpay.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.encrypt.AesBytesEncryptor;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class AESEncryptionConfig {
    @Value("${vault.master-key}")
    private String masterKey;

    @Bean
    public BytesEncryptor masterKeyEncryptor() {
        // Generate a random DEK (Data Encryption Key)
        byte[] masterKeyBytes = Base64.getDecoder().decode(masterKey);
        SecretKeySpec encryptedMasterKey = new SecretKeySpec(masterKeyBytes, "AES");

        // Create and return the BytesEncryptor using the generated DEK
        return new AesBytesEncryptor(encryptedMasterKey, KeyGenerators.secureRandom(12), AesBytesEncryptor.CipherAlgorithm.GCM);
    }

}
