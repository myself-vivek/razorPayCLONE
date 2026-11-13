package com.projectsByVivek.razorPayM.merchantService.dto.response;

import java.util.UUID;

public record WebhookConfigResponse(
        UUID id,
        String targetUrl,
        String webhookSecret,
        boolean enabled,
        String eventTypes
) {
}
