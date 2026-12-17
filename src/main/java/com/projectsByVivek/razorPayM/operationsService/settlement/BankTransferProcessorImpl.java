package com.projectsByVivek.razorPayM.operationsService.settlement;

import com.projectsByVivek.razorPayM.common.entity.Money;
import com.projectsByVivek.razorPayM.common.util.RandomizerUtil;
import com.projectsByVivek.razorPayM.operationsService.settlement.dto.BankTransferResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class BankTransferProcessorImpl implements BankTransferProcess {
    @Override
    public BankTransferResult initiate(UUID settlementId, UUID merchantId,
                                       Money amount, String bankAccount, String ifsc) {

        // call the bank API

        String registrationRef = "TXN_"+ RandomizerUtil.randomBase64(12);

        log.debug("Bank Transfer call completed for settlementId: {}, registrationRef: {}",
                settlementId, registrationRef);
        return new BankTransferResult(registrationRef);
    }
}
