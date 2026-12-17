package com.projectsByVivek.razorPayM.merchantService.api;

import com.projectsByVivek.razorPayM.common.dto.SettlementBankDetails;
import com.projectsByVivek.razorPayM.common.dto.WebhookTarget;

import java.util.List;
import java.util.UUID;

public interface MerchantLookupService {
    List<WebhookTarget> getActiveConfigForEvent(UUID merchantId, String eventType);

    List<UUID> listActiveMerchantIds();

    SettlementBankDetails getSettlementBankDetails(UUID merchantId);
}
