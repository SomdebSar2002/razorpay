package com.somdeb.razorpay.merchant.security;

import com.somdeb.razorpay.common.exception.TooManyRequestsException;
import com.somdeb.razorpay.common.ratelimit.RateLimitResult;
import com.somdeb.razorpay.common.ratelimit.RateLimiter;
import com.somdeb.razorpay.merchant.cache.ApiCacheEntry;
import com.somdeb.razorpay.merchant.cache.ApiKeyCache;
import com.somdeb.razorpay.merchant.entity.ApiKey;
import com.somdeb.razorpay.merchant.repository.ApiKeyRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.List;



@Component
@Slf4j
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {


    private static final String BASIC_PREFIX = "Basic ";
    private final ApiKeyRepository apiKeyRepository;
    private final MerchantContext merchantContext;
    private final HandlerExceptionResolver handlerExceptionResolver;
    private BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();
    private final ApiKeyCache apiKeyCache;
    private final RateLimiter rateLimiter;

    @Value("${app.rate-limit.use-case.api-key.requests-per-minute:60}")
    private Integer requestPerminute;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        log.info("ApiKeyAuthenticationFilter: Request URI: {}", request.getRequestURI());
        // Implement your API key authentication logic here
        // For example, you can check for the presence of an API key in the request headers
        try {
            String header = request.getHeader("Authorization");
            if (header == null || !header.startsWith(BASIC_PREFIX)) {
                filterChain.doFilter(request, response);
                return;
            }
            String[] apiKeyAndSecret = extractApiKeyAndSecret(header);
            if (apiKeyAndSecret == null || apiKeyAndSecret.length != 2) {
                throw new BadRequestException("Malformed Authorization header. Expected format: Basic <apiKey>:<apiSecret>");
            }
            String keyId = apiKeyAndSecret[0];
            String rawSecret = apiKeyAndSecret[1];

            ApiCacheEntry apiKeyEntry = apiKeyCache.get(keyId).orElseGet(()-> loadAndCache(keyId));
            if(apiKeyEntry == null||!apiKeyEntry.enabled()||!isValidApiKey(apiKeyEntry, rawSecret)) {
                throw new BadRequestException("Invalid API key or secret");
            }
            RateLimitResult rateLimitResult = rateLimiter.check(keyId, requestPerminute, 60);
            if (!rateLimitResult.isAllowed()) {
                throw new TooManyRequestsException("Rate limit exceeded. Please try again later.", rateLimitResult.retryAfterSeconds(), rateLimitResult.remainingRequests());
            }
            response.setHeader("X-RateLimit-Remaining", String.valueOf(rateLimitResult.remainingRequests()));
            response.setHeader("X-RateLimit-Limit", String.valueOf(requestPerminute));
            // If the API key is valid, you can set the authentication in the security context
            var authentication = new UsernamePasswordAuthenticationToken(keyId, null,
                    List.of(new SimpleGrantedAuthority("API_KEY_ROLE")));
            // Basic key_dlklk:secret_kjekjk3j
            SecurityContextHolder.getContext().setAuthentication(authentication);
            merchantContext.setMerchantId(apiKeyEntry.merchantId());
            merchantContext.setKeyId(apiKeyEntry.keyId());
            filterChain.doFilter(request, response);
        }
        catch (Exception e) {
            log.error("Error during API key authentication: {}", e.getMessage());
            handlerExceptionResolver.resolveException(request, response, null, e);
        }
    }
    private ApiCacheEntry loadAndCache(String keyId) {
        ApiKey apiKey = apiKeyRepository.findByKeyId(keyId).orElse(null);
        if (apiKey == null) {
            return null;
        }
        ApiCacheEntry cacheEntry = new ApiCacheEntry(apiKey.getKeyId(),
                apiKey.getKeySecretHash(),
                apiKey.getPreviousKeySecretHash(),
                apiKey.getGracePeriodExpiresAt(),
                apiKey.getMerchant().getId(),
                apiKey.getEnvironment(),
                apiKey.isEnabled()
                );
        apiKeyCache.put(keyId, cacheEntry);
        return cacheEntry;
    }
    private boolean isValidApiKey(ApiCacheEntry apiKeyEntry, String rawSecret) {
        // Implement your logic to validate the API key and secret
        // For example, you can compare the provided secret with the stored secret hash
        if(BCRYPT.matches(rawSecret, apiKeyEntry.keySecretHash())) {
            return true;
        }
        return  apiKeyEntry.isInGracePeriod()
                && apiKeyEntry.previousKeySecretHash()!=null
                && BCRYPT.matches(rawSecret, apiKeyEntry.previousKeySecretHash());
    }
    private String[] extractApiKeyAndSecret(String header) {
        // Remove the "Basic " prefix
        String encoded = header.substring(BASIC_PREFIX.length());
        String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        String[] parts = decoded.split(":", 2);
        if (parts.length != 2) {
            return null;
        }
        return parts;
    }
}
