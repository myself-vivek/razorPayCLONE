package com.projectsByVivek.razorPayM.operationsService.webhook;

import com.projectsByVivek.razorPayM.common.enums.WebhookEventStatus;
import com.projectsByVivek.razorPayM.operationsService.entity.WebHookEvent;
import com.projectsByVivek.razorPayM.operationsService.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebhookDeliveryScheduler {

    private final WebhookRetryQueue webhookRetryQueue;
    private final WebhookEventRepository webhookEventRepository;

    @Value("${app.webhook.delivery.poll-batch-size}")
    private int batchSize;

    @Scheduled(fixedRate = 1000)
    public void pollAndDeliver(){
        Set<UUID> due = webhookRetryQueue.pollDue(batchSize);

        if(due.isEmpty()) return;

        for(UUID webhookEventId : due){
            // TODO: executer
        }
    }

    @Scheduled(fixedRate = 10000)
    public void reconcileFromDatabase(){
        LocalDateTime now = LocalDateTime.now();

        List<WebHookEvent> due = webhookEventRepository
                .findByWebhookEventStatusAndNextRetryAtBefore(WebhookEventStatus.PENDING, now);

        for(WebHookEvent event : due){
            webhookRetryQueue.enqueueIfAbsent(event.getId(), event.getNextRetryAt());
        }
    }
}
