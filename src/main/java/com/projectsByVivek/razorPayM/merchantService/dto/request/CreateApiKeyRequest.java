package com.projectsByVivek.razorPayM.merchantService.dto.request;

import com.projectsByVivek.razorPayM.common.enums.EnvironmentType;

public record CreateApiKeyRequest(
        EnvironmentType environmentType
) {
}
