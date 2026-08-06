package com.projectsByVivek.razorPayM.vaultService.service;

import com.projectsByVivek.razorPayM.common.entity.Money;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcesserResponse;
import com.projectsByVivek.razorPayM.vaultService.dto.request.TokenizeRequest;
import com.projectsByVivek.razorPayM.vaultService.dto.response.TokenizeResponse;

import java.util.Map;
import java.util.UUID;

public interface VaultService {

    TokenizeResponse tokenize(TokenizeRequest tokenizeRequest, UUID merchantId);

    PaymentProcesserResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails);
}
