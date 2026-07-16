package com.projectsByVivek.razorPayM.merchantService.dto.response;

import com.projectsByVivek.razorPayM.common.enums.EnvironmentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApiKeyResponse(
        UUID id,
        String keyId,
        EnvironmentType environmentType,
        boolean enabled,
        LocalDateTime lastUsedAt,
        LocalDateTime createdAt
        ) {
}
