package com.projectsByVivek.razorPayM.paymentService.outbox;

import com.projectsByVivek.razorPayM.common.enums.EventAggregateType;
import com.projectsByVivek.razorPayM.paymentService.entity.OutboxEvent;
import com.projectsByVivek.razorPayM.paymentService.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EventPublisher {

    private final OutboxEventRepository outboxEventRepository;

    public void publish(EventAggregateType eventAggregateType, UUID aggregateId, String eventType,
                        Map<String, Object> payload){
        OutboxEvent outboxEvent = OutboxEvent.builder()
                .eventAggregateType(eventAggregateType)
                .aggregateId(aggregateId)
                .eventType(eventType)
                .payload(payload)
                .build();

        outboxEventRepository.save(outboxEvent);
    }
}
