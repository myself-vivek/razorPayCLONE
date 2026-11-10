package com.projectsByVivek.razorPayM.paymentService.outbox;

import com.projectsByVivek.razorPayM.common.config.KafkaProperties;
import com.projectsByVivek.razorPayM.common.enums.OutboxStatus;
import com.projectsByVivek.razorPayM.paymentService.entity.OutboxEvent;
import com.projectsByVivek.razorPayM.paymentService.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPoller {

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaProperties kafkaProperties;
    private final OutboxResultHandler outboxResultHandler;

    @Scheduled(fixedDelay = 5000)
    public void poll(){

        List<OutboxEvent> pendingEvents =
                outboxEventRepository.findByOutboxStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);

        for(OutboxEvent event : pendingEvents) {
            try {
                String topic = kafkaProperties.topicFor(event.getEventAggregateType());
                String key = extractMerchantId(event.getPayload());

                Map<String, Object> envelope = Map.of(
                        "eventType", event.getEventType(),
                        "aggregateType", event.getEventAggregateType(),
                        "aggregateId", event.getAggregateId().toString(),
                        "data", event.getPayload()
                );

                kafkaTemplate.send(topic, key, envelope).get(5, TimeUnit.SECONDS);

                outboxResultHandler.handleEventPublished(event);
            } catch (Exception e) {
                log.error("Outbox event failed, eventId: {}, attempts: {}", event.getId(), event.getAttempts());
                outboxResultHandler.handleEventFailed(event, e.getMessage());
            }
        }

    }

    private String extractMerchantId(Map<String, Object> payload){
        Object value = payload.get("merchantId");
        return value !=null ? value.toString() : "unknown";
    }
}
