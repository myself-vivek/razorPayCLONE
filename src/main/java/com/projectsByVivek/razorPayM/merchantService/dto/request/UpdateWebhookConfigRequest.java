package com.projectsByVivek.razorPayM.merchantService.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateWebhookConfigRequest(

        @NotBlank(message = "Webhook URL is required")
        @Size(max = 500)
        @Pattern(regexp = "^https?://.+", message = "Webhook URL must be a valid http(s) URL")
        String targetUrl,

        // Comma-separated fine-grained event types names
        @Size(max = 1000)
        String eventTypes
) {
}
