package com.projectsByVivek.razorPayM.merchantService.dto.response;

import com.projectsByVivek.razorPayM.common.enums.BusinessType;
import com.projectsByVivek.razorPayM.common.enums.MerchantStatus;

import java.util.UUID;

public record MerchantResponse (
        UUID id,
        String name,
        String email,
        String businessName,
        BusinessType businessType,
        MerchantStatus merchantStatus
){

}
