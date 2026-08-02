package com.projectsByVivek.razorPayM.paymentService.stateMachine;

import com.projectsByVivek.razorPayM.common.enums.PaymentActor;
import com.projectsByVivek.razorPayM.common.enums.PaymentEvent;
import com.projectsByVivek.razorPayM.common.enums.PaymentStatus;
import com.projectsByVivek.razorPayM.paymentService.entity.Payment;
import com.projectsByVivek.razorPayM.paymentService.entity.PaymentTransitionLog;
import com.projectsByVivek.razorPayM.paymentService.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {

    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;

    public PaymentStatus apply(Payment payment, PaymentEvent paymentEvent){
        PaymentStatus next = paymentStateMachine.transition(payment.getPaymentStatus(),paymentEvent);
        payment.setPaymentStatus(next);
        PaymentTransitionLog log = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(payment.getPaymentStatus())
                .paymentEvent(paymentEvent)
                .toStatus(next)
                .actor(PaymentActor.SYSTEM) // TODO: fetch merchant context to identify user
                .occurredAt(LocalDateTime.now())
                .build();

        paymentTransitionLogRepository.save(log);

        return next;
    }
}
