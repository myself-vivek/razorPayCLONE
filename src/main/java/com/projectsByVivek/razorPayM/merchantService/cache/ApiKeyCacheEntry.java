package com.projectsByVivek.razorPayM.merchantService.cache;

import com.projectsByVivek.razorPayM.common.enums.EnvironmentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApiKeyCacheEntry (
        String KeyId,
        String KeySecretHash,
        String previousKeySecretHash,
        LocalDateTime gracePeriodExpiresAt,
        UUID merchantId,
        EnvironmentType environment,
        boolean enabled
){
    public boolean isInGracePeriod(){
        return gracePeriodExpiresAt != null && LocalDateTime.now().isBefore(gracePeriodExpiresAt);
    }
}
