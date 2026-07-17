package com.projectsByVivek.razorPayM.merchantService.service;

import com.projectsByVivek.razorPayM.merchantService.dto.request.CreateApiKeyRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.response.ApiKeyCreateResponse;
import com.projectsByVivek.razorPayM.merchantService.dto.response.ApiKeyResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


public interface ApiKeyService {


    ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request);

    List<ApiKeyResponse> listByMerchant(UUID merchantId);

    void revoke(UUID merchantId, UUID keyId);

    ApiKeyCreateResponse rotate(UUID merchantId, UUID keyId);
}
