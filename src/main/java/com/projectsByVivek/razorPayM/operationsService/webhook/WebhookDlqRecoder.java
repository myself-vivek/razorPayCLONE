package com.projectsByVivek.razorPayM.operationsService.webhook;

import com.projectsByVivek.razorPayM.common.enums.WebhookEventStatus;
import com.projectsByVivek.razorPayM.operationsService.entity.DlqEvent;
import com.projectsByVivek.razorPayM.operationsService.entity.WebHookEvent;
import com.projectsByVivek.razorPayM.operationsService.repository.DlqEventRepository;
import com.projectsByVivek.razorPayM.operationsService.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebhookDlqRecoder {

    private final WebhookEventRepository webhookEventRepository;
    private final DlqEventRepository dlqEventRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordAfterAttemptsExhausted(WebHookEvent  webHookEvent, String finalError) {
        webHookEvent.setWebhookEventStatus(WebhookEventStatus.DEAD);
        webhookEventRepository.save(webHookEvent);

        DlqEvent dlqEvent = DlqEvent.builder()
                .webHookEvent(webHookEvent)
                .merchantId(webHookEvent.getMerchantId())
                .finalError(finalError)
                .payload(webHookEvent.getPayload())
                .build();

        dlqEventRepository.save(dlqEvent);
        log.debug("Recording the dlq event with dlqEvent Id: {}, webhookEventId: {}",
                dlqEvent.getId(),  webHookEvent.getId());
    }

    public void recordConsumerFailed(ConsumerRecord<String, Map<String, Object>> record, String error) {

        Map<String,Object> envelope = record.value();

        UUID merchantId = null;

        try{
            Map<String, Object> data = (Map<String, Object>) envelope.get("data");
            Object merchantIdRaw = data != null ? data.get("merchantId") : null;
            if(merchantIdRaw != null){
                merchantId = UUID.fromString(merchantIdRaw.toString());
            }
        } catch (Exception e){
            log.error("Faulty envelope of record = {}",record);
        }
        log.debug("Recording the dlq because consumer failed event with merchantId: {}",merchantId);
        DlqEvent dlqEvent = DlqEvent.builder()
                .webHookEvent(null)
                .merchantId(merchantId)
                .finalError(error)
                .payload(envelope != null ? envelope : Map.of())
                .build();

        dlqEventRepository.save(dlqEvent);
    }
}
