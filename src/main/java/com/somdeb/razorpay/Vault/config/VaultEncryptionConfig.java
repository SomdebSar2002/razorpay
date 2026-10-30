package com.somdeb.razorpay.Vault.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.encrypt.AesBytesEncryptor;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class VaultEncryptionConfig {

    @Value("${vault.dek:weoioednwe23320390ejij23}")
    private String masterKey;
    public static BytesEncryptor panEncryptor(byte[] dek)
    {
        SecretKeySpec encryptedDek = new SecretKeySpec(dek, "AES");

        return new AesBytesEncryptor(encryptedDek, KeyGenerators.secureRandom(12), AesBytesEncryptor.CipherAlgorithm.GCM);

    }
    @Bean
    public BytesEncryptor DekEncryptor() {
        // Generate a random DEK (Data Encryption Key)
        byte[] masterKeyBytes = Base64.getDecoder().decode(masterKey);
        SecretKeySpec encryptedMasterKey = new SecretKeySpec(masterKeyBytes, "AES");

        // Create and return the BytesEncryptor using the generated DEK
        return new AesBytesEncryptor(encryptedMasterKey, KeyGenerators.secureRandom(12), AesBytesEncryptor.CipherAlgorithm.GCM);
    }
}
