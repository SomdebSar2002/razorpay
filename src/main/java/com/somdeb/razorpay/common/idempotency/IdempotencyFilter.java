package com.somdeb.razorpay.common.idempotency;

import com.somdeb.razorpay.common.exception.IdempotencyConflictException;
import com.somdeb.razorpay.common.idempotency.impl.RedisIdempotencyStore;
import com.somdeb.razorpay.merchant.security.MerchantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class IdempotencyFilter extends OncePerRequestFilter {
    private final RedisIdempotencyStore redisIdempotencyStore;
    private final MerchantContext merchantContext;
    private static final Set<String> IDEMPOTENT_METHODS = Set.of("POST", "PUT", "DELETE");
    private static final Duration  COMPLETED_TTL = Duration.ofSeconds(60 * 60 * 24); // 24 hours
    private static final Duration  IN_PROGRESS_TTL = Duration.ofSeconds(60 * 5); // 5 minutes
    private final HandlerExceptionResolver handlerExceptionResolver;
    private static final String SEPARATOR = "|";
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if(!IDEMPOTENT_METHODS.contains(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }
        String idempotencyKey = request.getHeader("X-Idempotency-Key");
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }
        UUID merchantId = merchantContext.getMerchantId();
        String key = merchantId!=null?merchantId.toString()+idempotencyKey: idempotencyKey;
        boolean claimed = redisIdempotencyStore.setIfAbsent(key, IN_PROGRESS_TTL);
        if(!claimed)
        {
            Optional<String> status = redisIdempotencyStore.get(key);
            //if another thread is processing the same idempotency key, we can either wait or return a conflict response. Here, we choose to return a conflict response.
            if(status.isPresent() && !status.get().equals("IN_PROGRESS"))
            {
                 replay(request,response,status.get());

            }
            else
            {
                var except = new IdempotencyConflictException("Idempotency key is already in progress. Please wait for the previous request to complete.");
                handlerExceptionResolver.resolveException(request, response, null, except);
            }
            return;
        }
        //first time caching
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
        try{
            filterChain.doFilter(request,wrappedResponse);
        }
        finally{
            int status = wrappedResponse.getStatus();
            byte body[] = wrappedResponse.getContentAsByteArray();
            String responseBody = new String(body, StandardCharsets.UTF_8);
            if(status<400 && body.length>0)
            {
                String value = status+SEPARATOR+responseBody;
                redisIdempotencyStore.store(key,value,COMPLETED_TTL);
                log.info("Idempotency key {} stored with response: {}", key, value);
            }
            else
            {
                   redisIdempotencyStore.delete(key);
                     log.info("Idempotency key {} failed with status: {}", key, responseBody);
            }
            wrappedResponse.copyBodyToResponse();
        }

    }
    private void replay(HttpServletRequest request, HttpServletResponse response, String value) throws IOException {
        int index = value.indexOf(SEPARATOR);
        if(index<0)
        {
            var except = new IdempotencyConflictException("Idempotency key is already in progress. Please wait for the previous request to complete.");
            handlerExceptionResolver.resolveException(request, response, null, except);
            return;
        }
        int status = Integer.parseInt(value.substring(0,index));
        String body = value.substring(index+1);
        response.setStatus(status);
        response.getWriter().write(body);
        log.info("Replaying idempotent response for key {} with status: {} and body: {}", request.getHeader("X-Idempotency-Key"), status, body);
    }
}
