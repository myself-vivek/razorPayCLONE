package com.projectsByVivek.razorPayM.vaultService.service;

import com.projectsByVivek.razorPayM.vaultService.dto.request.TokenizeRequest;
import com.projectsByVivek.razorPayM.vaultService.dto.response.TokenizeResponse;

import java.util.UUID;

public interface VaultService {

    TokenizeResponse tokenize(TokenizeRequest tokenizeRequest, UUID merchantId);
}
