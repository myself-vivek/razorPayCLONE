package com.projectsByVivek.razorPayM.merchantService.service.impl;

import com.projectsByVivek.razorPayM.common.exception.ResourceNotFoundException;
import com.projectsByVivek.razorPayM.common.util.RandomizerUtil;
import com.projectsByVivek.razorPayM.merchantService.dto.request.CreateApiKeyRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.response.ApiKeyCreateResponse;
import com.projectsByVivek.razorPayM.merchantService.entity.ApiKey;
import com.projectsByVivek.razorPayM.merchantService.entity.Merchant;
import com.projectsByVivek.razorPayM.merchantService.repository.ApiKeyRepository;
import com.projectsByVivek.razorPayM.merchantService.repository.MerchantRepository;
import com.projectsByVivek.razorPayM.merchantService.service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiKeyServiceImpl implements ApiKeyService {

    private final MerchantRepository merchantRepository;
    private final ApiKeyRepository apiKeyRepository;

    @Override
    public ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request) {

        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(()-> new ResourceNotFoundException("merchant",merchantId));

        String keyId = "rzp_"+request.environmentType()
                .name().toUpperCase()+"_"+ RandomizerUtil.randomBase64(24);
        String rawSecret = RandomizerUtil.randomBase64(40);

        ApiKey apiKey = ApiKey.builder()
                .merchant(merchant)
                .keyId(keyId)
                .keySecretHash(rawSecret) // todo
                .environmentType(request.environmentType())
                .build();

        apiKey = apiKeyRepository.save(apiKey);


        return new ApiKeyCreateResponse(apiKey.getId(), keyId, rawSecret, request.environmentType());
    }
}
