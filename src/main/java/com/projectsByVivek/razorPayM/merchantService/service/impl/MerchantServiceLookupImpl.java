package com.projectsByVivek.razorPayM.merchantService.service.impl;

import com.projectsByVivek.razorPayM.common.dto.SettlementBankDetails;
import com.projectsByVivek.razorPayM.common.dto.WebhookTarget;
import com.projectsByVivek.razorPayM.common.enums.MerchantStatus;
import com.projectsByVivek.razorPayM.common.exception.ResourceNotFoundException;
import com.projectsByVivek.razorPayM.merchantService.api.MerchantLookupService;
import com.projectsByVivek.razorPayM.merchantService.entity.Merchant;
import com.projectsByVivek.razorPayM.merchantService.repository.MerchantRepository;
import com.projectsByVivek.razorPayM.merchantService.repository.WebhookConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MerchantServiceLookupImpl implements MerchantLookupService {

    private final WebhookConfigRepository webhookConfigRepository;
    private final MerchantRepository merchantRepository;
    private final BytesEncryptor bytesEncryptor;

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

    @Override
    public List<UUID> listActiveMerchantIds() {
        return merchantRepository.findByMerchantStatus(MerchantStatus.ACTIVE)
                .stream().map(m -> m.getId()).toList();
    }

    @Override
    public SettlementBankDetails getSettlementBankDetails(UUID merchantId) {
        Merchant merchant = merchantRepository.findById(merchantId).orElseThrow(
                ()-> new ResourceNotFoundException("Merchant", merchantId));

        return new SettlementBankDetails(
          merchant.getSettlementBankAccount(),
          merchant.getSettlementBankIfsc(),
          merchant.getSettlementBankAccountHolderName()
        );
    }
}
