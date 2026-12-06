package com.projectsByVivek.razorPayM.operationsService.webhook;

import com.projectsByVivek.razorPayM.common.enums.WebhookEventStatus;
import com.projectsByVivek.razorPayM.operationsService.entity.WebHookEvent;
import com.projectsByVivek.razorPayM.operationsService.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebhookDeliveryExecutor {

    private final WebhookEventRepository webhookEventRepository;
    private final WebhookRetryQueue webhookRetryQueue;
    private final RestClient restClient;
    private final WebhookDlqRecoder webhookDlqRecoder;

    @Value("${app.webhook.delivery.signature-header}")
    private String signatureHeader;

    private static final List<Duration> BACKOFF = List.of(
      Duration.ofMinutes(1), Duration.ofMinutes(5), Duration.ofMinutes(15),
            Duration.ofMinutes(30), Duration.ofHours(2), Duration.ofHours(8),
            Duration.ofHours(24)
    );

    private final int MAX_ATTEMPTS = 8;

    @Transactional
    public void deliver(UUID webhookEventId){

        log.debug("Starting webhook delivery for eventId={}", webhookEventId);

        Optional<WebHookEvent> webHookEvent =  webhookEventRepository.findById(webhookEventId);

        if(webHookEvent.isEmpty()){
            log.warn("Webhook event with id {} not found", webhookEventId);
            return;
        }

        WebHookEvent event = webHookEvent.get();

        if(event.getWebhookEventStatus() == WebhookEventStatus.DELIVERED
                || event.getWebhookEventStatus() ==  WebhookEventStatus.DEAD){
            log.warn("Cannot deliver the event {} in status {}", webhookEventId,
                    event.getWebhookEventStatus());
            return;
        }

        event.setAttempts(event.getAttempts() + 1);

        event.setLastAttemptAt(LocalDateTime.now());

        log.debug("Sending webhook request: eventId={}, url={}, attempt={}",
                event.getId(),
                event.getTargetUrl(),
                event.getAttempts());

        try{

            var response = restClient.post()
                    .uri(event.getTargetUrl())
                    .header(signatureHeader, event.getSignature())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "event", event.getEventType(),
                            "payload",  event.getPayload()
                    ))
                    .retrieve()
                    .toBodilessEntity();

            int statusCode = response.getStatusCode().value();
            event.setLastResponseCode(statusCode);

            if(response.getStatusCode().is2xxSuccessful()){
                event.setWebhookEventStatus(WebhookEventStatus.DELIVERED);
                event.setDeliveredAt(LocalDateTime.now());
                webhookEventRepository.save(event);
                log.debug("Webhook HTTP response: eventId={}, status={}",
                        event.getId(), statusCode);
                return;
            }
            handleAttemptedFailed(event,"HTTP"+statusCode);

        } catch (RestClientException e){
            log.error("Webhook HTTP request failed: eventId={}, error={}",
                    webhookEventId, e.getMessage(), e);
            event.setLastResponseBody(e.getMessage());
            handleAttemptedFailed(event, e.getMessage());
        }
    }

    private void handleAttemptedFailed(WebHookEvent event, String error) {
        event.setLastResponseBody(error);

        if(event.getAttempts() >= MAX_ATTEMPTS){
            event.setWebhookEventStatus(WebhookEventStatus.DEAD);
            webhookDlqRecoder.recordAfterAttemptsExhausted(event, error);
            return;
        }

        Duration backoff = BACKOFF.get(event.getAttempts() - 1);
        LocalDateTime nextRetryAt = LocalDateTime.now().plus(backoff);

        event.setWebhookEventStatus(WebhookEventStatus.FAILED);
        event.setNextRetryAt(nextRetryAt);
        webhookEventRepository.save(event);

        webhookRetryQueue.enqueue(event.getId(), nextRetryAt);
        log.error("Webhook event with id {} has been failed with attempts, next retry at: {} = {}",
                event.getId(), event.getAttempts(), nextRetryAt);
    }
}
