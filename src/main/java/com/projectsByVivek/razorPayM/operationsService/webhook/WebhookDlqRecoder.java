package com.projectsByVivek.razorPayM.operationsService.webhook;

import com.projectsByVivek.razorPayM.common.enums.WebhookEventStatus;
import com.projectsByVivek.razorPayM.operationsService.entity.DlqEvent;
import com.projectsByVivek.razorPayM.operationsService.entity.WebHookEvent;
import com.projectsByVivek.razorPayM.operationsService.repository.DlqEventRepository;
import com.projectsByVivek.razorPayM.operationsService.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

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
    }
}
