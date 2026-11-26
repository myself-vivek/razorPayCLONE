package com.projectsByVivek.razorPayM.operationsService.repository;

import com.projectsByVivek.razorPayM.common.enums.WebhookEventStatus;
import com.projectsByVivek.razorPayM.operationsService.entity.WebHookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface WebhookEventRepository extends JpaRepository<WebHookEvent, UUID> {
    List<WebHookEvent> findByWebhookEventStatusAndNextRetryAtBefore(WebhookEventStatus webhookEventStatus, LocalDateTime now);
}
