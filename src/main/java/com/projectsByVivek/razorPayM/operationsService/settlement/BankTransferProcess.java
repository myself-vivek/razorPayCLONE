package com.projectsByVivek.razorPayM.operationsService.settlement;

import com.projectsByVivek.razorPayM.common.entity.Money;
import com.projectsByVivek.razorPayM.operationsService.settlement.dto.BankTransferResult;

import java.util.UUID;

// bank part
public interface BankTransferProcess {

    BankTransferResult initiate(UUID settlementId, UUID merchantId,
                                Money amount, String bankAccount, String ifsc);
}
