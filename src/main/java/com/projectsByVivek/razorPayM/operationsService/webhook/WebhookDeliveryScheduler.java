package com.projectsByVivek.razorPayM.operationsService.webhook;

import com.projectsByVivek.razorPayM.common.enums.WebhookEventStatus;
import com.projectsByVivek.razorPayM.operationsService.entity.WebHookEvent;
import com.projectsByVivek.razorPayM.operationsService.repository.WebhookEventRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebhookDeliveryScheduler {

    private final WebhookRetryQueue webhookRetryQueue;
    private final WebhookEventRepository webhookEventRepository;
    private final WebhookDeliveryExecutor webhookDeliveryExecutor;
    private ExecutorService virtualThreadExecutor;

    @PostConstruct
    void init(){
        virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();
    }

    @PreDestroy
    void shutdown(){
        virtualThreadExecutor.shutdown();
    }

    @Value("${app.webhook.delivery.poll-batch-size}")
    private int batchSize;

    @Scheduled(fixedRate = 1000)
    public void pollAndDeliver(){
        Set<UUID> due = webhookRetryQueue.pollDue(batchSize);

        if(due.isEmpty()) return;

        log.debug("Found {} webhook events ready for delivery", due.size());

        for(UUID webhookEventId : due){

            virtualThreadExecutor.submit(()-> {

                log.debug("Submitting webhook delivery for eventId={}", webhookEventId);
                try{
                    webhookDeliveryExecutor.deliver(webhookEventId);
                } catch (Exception e){
                    log.error("Unexpected error delivering webhook eventId={}",
                            webhookEventId, e);
                };

            });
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
