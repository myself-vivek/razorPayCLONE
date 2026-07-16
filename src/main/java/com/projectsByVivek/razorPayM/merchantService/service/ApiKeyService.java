package com.projectsByVivek.razorPayM.merchantService.service;

import com.projectsByVivek.razorPayM.merchantService.dto.request.CreateApiKeyRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.response.ApiKeyCreateResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.util.UUID;


public interface ApiKeyService {


    ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request);
}
