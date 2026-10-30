package com.somdeb.razorpay.merchant.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String secretKey;
    private SecretKey getSecretKey() {
       return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }
    public String generateAccessToken(String email, UUID merchantId, String role){
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(3600)))
                .claim("merchantId", merchantId)
                .claim("role", role)
                .signWith(getSecretKey())
                .compact();
    }
    public Claims verifyToken(String accessToken) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(accessToken)
                .getPayload();
    }
    public String extractRole(Claims claims) {
        return claims.get("role", String.class);
    }

    public String extractMerchantId(Claims claims) {
        return claims.get("merchantId", String.class);
    }
}
