package com.projectsByVivek.razorPayM.paymentService.simulator;

import com.projectsByVivek.razorPayM.common.enums.ChaosMode;
import com.projectsByVivek.razorPayM.common.enums.PaymentStatus;
import com.projectsByVivek.razorPayM.common.util.RandomizerUtil;
import com.projectsByVivek.razorPayM.paymentService.entity.Payment;
import com.projectsByVivek.razorPayM.paymentService.repository.PaymentRepository;
import com.projectsByVivek.razorPayM.paymentService.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BankCallbackSimulator {

    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final SimulatorConfig simulatorConfig;

    //@Scheduled(fixedDelayString = "${payment.simulator.poll-interval-ms}")
    public void processCallback(){

        LocalDateTime globalWindow = LocalDateTime.now().minusSeconds(1);

        List<Payment> candidates =
                paymentRepository.findByPaymentStatusAndCreatedAtBefore(PaymentStatus.AUTHORIZING, globalWindow);

        if(candidates.isEmpty()) return;

        for(Payment payment : candidates){
            simulateCallback(payment);
        }
    }

    private void simulateCallback(Payment payment) {
        SimulatorConfig.MethodSimulatorConfig methodSimulatorConfig =
                simulatorConfig.configFor(payment.getPaymentMethod());

        LocalDateTime dueAt = dueAt(payment,methodSimulatorConfig);

        if(LocalDateTime.now().isBefore(dueAt)){
            return;
        }
        ChaosMode chaosMode = simulatorConfig.getChaosMode();

        switch (chaosMode){
            case SUCCESS -> resolve(payment,true);
            case FAILURE -> resolve(payment,false);
            case TIMEOUT -> {
                log.debug("BankCallback simulator: Payment Timeout");
            }
            case NORMAL, SLOW -> resolve(payment,shouldApprove(payment,methodSimulatorConfig));
        }
    }
    private void resolve(Payment payment, boolean approve){
        if(approve){
            String bankRef = "SIM_BANK_REF"+ RandomizerUtil.randomBase64(8);
            paymentService.resolveAuthorization
                    (payment.getId(),true,bankRef,null,null);
        } else {
            paymentService.resolveAuthorization
                    (payment.getId(),false,null,
                            "SIM_BANK_ERROR_CODE","Bank failed");
        }
    }
    private boolean shouldApprove
            (Payment payment,SimulatorConfig.MethodSimulatorConfig methodConfig){
        int bucket = Math.abs(payment.getId().hashCode()) % 100;
        return bucket < methodConfig.getSuccessRate();
    }

    private LocalDateTime dueAt
            (Payment payment, SimulatorConfig.MethodSimulatorConfig methodConfig){
        int range = methodConfig.getMaxDelaySeconds() - methodConfig.getMinDelaySeconds();

        int delaySeconds = methodConfig.getMinDelaySeconds() +
                Math.abs(payment.getId().hashCode()) % (range+1);

        if(simulatorConfig.getChaosMode() == ChaosMode.SLOW){
            delaySeconds *= 2;
        }
        return payment.getCreatedAt().plusSeconds(delaySeconds);
    }
}
