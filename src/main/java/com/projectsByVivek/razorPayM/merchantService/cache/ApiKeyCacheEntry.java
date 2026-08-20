package com.projectsByVivek.razorPayM.merchantService.cache;

import com.projectsByVivek.razorPayM.common.enums.EnvironmentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApiKeyCacheEntry (
        String keyId,
        String keySecretHash,
        String previousKeySecretHash,
        LocalDateTime gracePeriodExpiresAt,
        UUID merchantId,
        EnvironmentType environmentType,
        boolean enabled
){
    public boolean isInGracePeriod(){
        return gracePeriodExpiresAt != null && LocalDateTime.now().isBefore(gracePeriodExpiresAt);
    }
}
