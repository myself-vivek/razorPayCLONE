package com.projectsByVivek.razorPayM.merchantService.service;

import com.projectsByVivek.razorPayM.merchantService.dto.request.UpdateWebhookConfigRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.response.WebhookConfigResponse;
import com.projectsByVivek.razorPayM.merchantService.mapper.WebhookConfigMapper;

import java.util.List;
import java.util.UUID;

public interface WebhookConfigService {

    WebhookConfigResponse create(UUID merchantId, UpdateWebhookConfigRequest request);

    List<WebhookConfigResponse> list(UUID merchantId);

    WebhookConfigResponse getById(UUID merchantId, UUID configId);

    WebhookConfigResponse update(UUID merchantId, UUID configId, UpdateWebhookConfigRequest request);

    void delete(UUID merchantId, UUID configId);
}
