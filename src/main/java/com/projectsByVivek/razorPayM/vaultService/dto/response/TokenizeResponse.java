package com.projectsByVivek.razorPayM.vaultService.dto.response;

import com.projectsByVivek.razorPayM.common.enums.CardBrand;

public record TokenizeResponse (
        String token,
        String lastFour,
        CardBrand cardBrand,
        Integer expiryMonth,
        Integer expiryYear
){
}
