package com.projectsByVivek.razorPayM.merchantService.service.impl;

import com.projectsByVivek.razorPayM.common.exception.ResourceNotFoundException;
import com.projectsByVivek.razorPayM.common.util.RandomizerUtil;
import com.projectsByVivek.razorPayM.merchantService.api.MerchantWebhookApi;
import com.projectsByVivek.razorPayM.merchantService.dto.request.UpdateWebhookConfigRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.response.WebhookConfigResponse;
import com.projectsByVivek.razorPayM.common.dto.WebhookTarget;
import com.projectsByVivek.razorPayM.merchantService.entity.Merchant;
import com.projectsByVivek.razorPayM.merchantService.entity.MerchantWebhookConfig;
import com.projectsByVivek.razorPayM.merchantService.mapper.WebhookConfigMapper;
import com.projectsByVivek.razorPayM.merchantService.repository.MerchantRepository;
import com.projectsByVivek.razorPayM.merchantService.repository.WebhookConfigRepository;
import com.projectsByVivek.razorPayM.merchantService.service.WebhookConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookConfigServiceImpl implements WebhookConfigService, MerchantWebhookApi {

    private final MerchantRepository merchantRepository;
    private final WebhookConfigRepository webhookConfigRepository;
    private final BytesEncryptor bytesEncryptor;
    private final WebhookConfigMapper webhookConfigMapper;



    private String validateEventType(String eventType) {

        if (eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException("Event type cannot be empty");
        }

        return eventType.trim().toUpperCase();
    }


    @Override
    public WebhookConfigResponse create(UUID merchantId, UpdateWebhookConfigRequest request) {

        Merchant merchant = merchantRepository.findById(merchantId).orElseThrow(
                () -> new ResourceNotFoundException("Merchant", merchantId));

        String rawSecret = RandomizerUtil.randomBase64(32);
        String encryptedSecret = Base64.getEncoder().encodeToString(
                bytesEncryptor.encrypt(rawSecret.getBytes(StandardCharsets.UTF_8)));

        MerchantWebhookConfig merchantWebhookConfig = MerchantWebhookConfig.builder()
                .merchant(merchant)
                .targetUrl(request.targetUrl())
                .enable(true)
                .eventType(validateEventType(request.eventType()))
                .webhookSecret(encryptedSecret)
                .build();

        merchantWebhookConfig = webhookConfigRepository.save(merchantWebhookConfig);

        return webhookConfigMapper.toResponse(merchantWebhookConfig, rawSecret);
    }

    @Override
    public List<WebhookConfigResponse> list(UUID merchantId) {
        return webhookConfigRepository.findByMerchant_Id(merchantId).stream()
                .map(config -> webhookConfigMapper.toResponse(config, null))
                .toList();
    }

    @Override
    public WebhookConfigResponse getById(UUID merchantId, UUID configId) {
        MerchantWebhookConfig config = requireOwnedConfig(merchantId, configId);

        return webhookConfigMapper.toResponse(config, null);
    }

    @Override
    @Transactional
    public WebhookConfigResponse update(UUID merchantId, UUID configId, UpdateWebhookConfigRequest request) {
        MerchantWebhookConfig config = requireOwnedConfig(merchantId, configId);
        config.setTargetUrl(request.targetUrl());
        config.setEventType(validateEventType(request.eventType()));
        log.info("Merchant webhook config updated id={}, merchantId={}", configId, merchantId);
        return webhookConfigMapper.toResponse(config, null);
    }

    @Override
    @Transactional
    public void delete(UUID merchantId, UUID configId) {

        MerchantWebhookConfig config = requireOwnedConfig(merchantId, configId);
        webhookConfigRepository.delete(config);
        log.info("Merchant webhook deleted id={} merchantId={}", configId, merchantId);

    }

    private MerchantWebhookConfig requireOwnedConfig(UUID merchantId, UUID configId){
        return webhookConfigRepository.findByIdAndMerchant_Id(configId, merchantId)
                .orElseThrow(()-> new ResourceNotFoundException("MerchantWebhookConfig", configId));
    }

    @Override
    public List<WebhookTarget> getActiveConfigForEvent(UUID merchantId, String eventType) {
        return webhookConfigRepository.findByMerchant_IdAndEnableTrue(merchantId)
                .stream().filter(config -> config.isSubscribedTo(eventType))
                .map(config ->{

                    byte [] encryptedSecretBytes = Base64.getDecoder().decode(config.getWebhookSecret());
                    byte [] decryptedSecretBytes =
                            bytesEncryptor.decrypt(encryptedSecretBytes);

                    return new WebhookTarget(config.getId(), config.getTargetUrl(),
                            new String(decryptedSecretBytes, StandardCharsets.UTF_8));
                }).toList();

    }
}
