package com.projectsByVivek.razorPayM.operationsService.settlement;

import com.projectsByVivek.razorPayM.common.enums.SettlementStatus;
import com.projectsByVivek.razorPayM.common.util.RandomizerUtil;
import com.projectsByVivek.razorPayM.operationsService.entity.Settlement;
import com.projectsByVivek.razorPayM.operationsService.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BankSettlementCallbackSimulator {

    private final SettlementRepository settlementRepository;
    private final SettlementTransactionExecutor settlementTransactionExecutor;

    @Scheduled(fixedDelayString = "5000")
    public void processCallbacks(){
        List<Settlement> settlements = settlementRepository
                .findBySettlementStatus(SettlementStatus.TRANSFER_PENDING);

        if(settlements.isEmpty()) return;

        for(Settlement settlement : settlements){
            simulateCallbacks(settlement);
        }
    }

    private void simulateCallbacks(Settlement settlement){
       log.info("Initiating settlement callback for settlementId: {}", settlement.getId());

       settlementTransactionExecutor.resolveTransfer(settlement.getId(), null, null);
    }
}
