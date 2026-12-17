package com.projectsByVivek.razorPayM.operationsService.webhook;

import com.projectsByVivek.razorPayM.common.dto.WebhookTarget;
import com.projectsByVivek.razorPayM.common.enums.WebhookEventStatus;
import com.projectsByVivek.razorPayM.common.util.SignerUtil;
import com.projectsByVivek.razorPayM.merchantService.api.MerchantLookupService;
import com.projectsByVivek.razorPayM.operationsService.entity.WebHookEvent;
import com.projectsByVivek.razorPayM.operationsService.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.dao.DataAccessException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.transaction.CannotCreateTransactionException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebhookKafkaConsumer {

    private final MerchantLookupService merchantLookupService;
    private final ObjectMapper objectMapper;
    private final SignerUtil signerUtil;
    private final WebhookEventRepository webhookEventRepository;
    private final WebhookRetryQueue webhookRetryQueue;
    private final WebhookDlqRecoder webhookDlqRecoder;

    @KafkaListener(topics = {
            "${app.kafka.topics.payment:payment.events}",
            "${app.kafka.topics.order:order.events}",
            "${app.kafka.topics.refund:refund.events}",
            "${app.kafka.topics.settlement:settlements.events}",
    })
    public void onWebhookEvent(ConsumerRecord<String , Map<String, Object>> record, Acknowledgment ack){
        try{
            Map<String, Object> envelop = record.value();
            Map<String, Object> data = (Map<String, Object>) envelop.get("data");
            String eventType = (String) envelop.get("eventType");

            Object merchantIdRaw = data.get("merchantId");

            if(merchantIdRaw == null){
                log.warn("No merchant id found, skipping the event {}", eventType);
                ack.acknowledge();
                return;
            }

            UUID merchantId = UUID.fromString(merchantIdRaw.toString());

            List<WebhookTarget> targets = merchantLookupService.getActiveConfigForEvent(merchantId, eventType);
            if(targets.isEmpty()){
                log.warn("No webhook target was found, skipping the event {}", eventType);
                ack.acknowledge();
                return;
            }

            Map<String, Object> signatureData = Map.of("event", eventType, "payload", data);

            String signatureJson = objectMapper.writeValueAsString(signatureData);

            for(WebhookTarget target : targets){

                String signature = signerUtil.sign(signatureJson, target.webhookSecret());

                WebHookEvent webHookEvent = WebHookEvent.builder()
                        .merchantId(merchantId)
                        .eventType(eventType)
                        .payload(data)
                        .targetUrl(target.targetUrl())
                        .signature(signature)
                        .webhookEventStatus(WebhookEventStatus.PENDING)
                        .nextRetryAt(LocalDateTime.now())
                        .build();

                webHookEvent = webhookEventRepository.save(webHookEvent);

                webhookRetryQueue.enqueue(webHookEvent.getId(), webHookEvent.getNextRetryAt());
                log.debug("Created a webhook event with id={}, eventType={}", webHookEvent.getId(), eventType);
            }

            ack.acknowledge();
        } catch (DataAccessException | CannotCreateTransactionException dbDown){
            log.error("Webhook consumer failed due to DB down, Could not process the record offset: {}",
                    record.offset());
        } catch (Exception logicError){

            webhookDlqRecoder.recordConsumerFailed(record, logicError.getMessage());

            ack.acknowledge();
        }
    }
}
