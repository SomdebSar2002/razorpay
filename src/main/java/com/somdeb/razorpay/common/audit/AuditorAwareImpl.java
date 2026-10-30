package com.somdeb.razorpay.common.audit;

import com.somdeb.razorpay.merchant.security.MerchantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("auditorAwareImpl")
@RequiredArgsConstructor
public class AuditorAwareImpl implements AuditorAware<String> {

    private final MerchantContext merchantContext;
    @Override
    public Optional<String> getCurrentAuditor() {
        try {
            String keyId = merchantContext.getKeyId();
            if (keyId != null && !keyId.isBlank()) {
                return Optional.of(keyId);
            }
            if (merchantContext.getMerchantId() != null) {
                return Optional.of("Merchant_ID" + merchantContext.getMerchantId());
            }
        }
        catch (Exception e)
        {
            //ignore exception, return SYSTEM as auditor
        }
        // Implement logic to retrieve the current auditor (e.g., from security context)
        return Optional.of("SYSTEM"); // Placeholder implementation
    }
}
