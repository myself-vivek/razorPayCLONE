package com.projectsByVivek.razorPayM.merchantService.dto.response;

import com.projectsByVivek.razorPayM.common.enums.EnvironmentType;

import java.util.UUID;

public record ApiKeyCreateResponse(
        UUID id,
        String keyId,
        String keySecretKey,
        EnvironmentType environmentType
) {
}
