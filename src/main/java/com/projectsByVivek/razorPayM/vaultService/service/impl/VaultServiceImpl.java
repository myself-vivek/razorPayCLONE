package com.projectsByVivek.razorPayM.vaultService.service.impl;

import com.projectsByVivek.razorPayM.common.entity.Money;
import com.projectsByVivek.razorPayM.common.enums.CardBrand;
import com.projectsByVivek.razorPayM.common.exception.ResourceNotFoundException;
import com.projectsByVivek.razorPayM.common.util.RandomizerUtil;
import com.projectsByVivek.razorPayM.paymentService.processor.PaymentProcessor;
import com.projectsByVivek.razorPayM.paymentService.processor.PaymentProcessorRouter;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcesserResponse;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcessorRequest;
import com.projectsByVivek.razorPayM.vaultService.config.VaultEncryptionConfig;
import com.projectsByVivek.razorPayM.vaultService.dto.request.TokenizeRequest;
import com.projectsByVivek.razorPayM.vaultService.dto.response.TokenizeResponse;
import com.projectsByVivek.razorPayM.vaultService.entity.CardToken;
import com.projectsByVivek.razorPayM.vaultService.entity.VaultCard;
import com.projectsByVivek.razorPayM.vaultService.repository.CardTokenRepository;
import com.projectsByVivek.razorPayM.vaultService.repository.VaultCardRepository;
import com.projectsByVivek.razorPayM.vaultService.service.VaultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VaultServiceImpl implements VaultService {

    private final VaultCardRepository vaultCardRepository;
    private final CardTokenRepository cardTokenRepository;
    private final BytesEncryptor dekEncryptor;
    private final PaymentProcessorRouter paymentProcessorRouter;


    @Override
    @Transactional
    public TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId) {

        String lastFour = request.pan().substring(request.pan().length()-4);
        String bin = request.pan().substring(0,6);

        CardBrand cardBrand = detectBrand(request.pan());

        byte [] dek = KeyGenerators.secureRandom(32).generateKey();
        byte [] encryptedPan = VaultEncryptionConfig.panEncryptor(dek).encrypt(request.pan().getBytes(StandardCharsets.UTF_8));
        byte [] encryptedDek = dekEncryptor.encrypt(dek);

        VaultCard vaultCard = vaultCardRepository.save(VaultCard.builder()
                .brand(cardBrand)
                .expiryYear(String.valueOf(request.expiryYear()))
                .expiryMonth(String.valueOf(request.expiryMonth()))
                .bin(bin)
                .lastFour(lastFour)
                .encryptedDek(encryptedDek)
                .encryptedPan(encryptedPan)
                .cardHolderName(request.cardHolderName())
                .build());

        String token = "tok_"+ RandomizerUtil.randomBase64(32);


        cardTokenRepository.save(CardToken.builder()
                        .vaultCard(vaultCard)
                        .token(token)
                        .customer(request.customerId())
                        .merchant(merchantId)
                .build());


        return new TokenizeResponse(token,lastFour,cardBrand, request.expiryMonth(), request.expiryYear());
    }

    @Override
    @Transactional
    public PaymentProcesserResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails) {
        CardToken cardToken = cardTokenRepository.findByTokenAndRevokedAtNull(token)
                .orElseThrow(()->new ResourceNotFoundException("Card token not found",token));

        VaultCard vaultCard = cardToken.getVaultCard();
        byte [] panBytes = null;

        try {
            byte[] dek = dekEncryptor.decrypt(vaultCard.getEncryptedDek());

            panBytes = VaultEncryptionConfig.panEncryptor(dek).decrypt(vaultCard.getEncryptedPan());

            String pan = new String(panBytes, StandardCharsets.UTF_8);

            String expiry = vaultCard.getExpiryMonth() + "/" + vaultCard.getExpiryYear();

            PaymentProcessorRequest paymentProcessorRequest =
                    PaymentProcessorRequest.card(paymentId, pan, expiry, amount, methodDetails);

            log.info("Vault charge registered with token: {}**********", token.substring(0, 4));



            return paymentProcessorRouter.charge(paymentProcessorRequest);

        } catch (Exception e){
            log.warn("Vault charge fail token: {}",token.substring(0,4));
            return new PaymentProcesserResponse.failed("VAULT_CHARGE_FAIL", e.getMessage());
        } finally {
            if (panBytes != null ) Arrays.fill(panBytes, (byte) 0);
        }
    }

    private CardBrand detectBrand(String pan) {
        pan = pan.replaceAll("\\s+", "");
        if (pan.matches("^4\\d{12}(\\d{3})?$")) {
            return CardBrand.VISA;
        }
        if (pan.matches("^(5[1-5]\\d{4}|2(2[2-9]\\d{2}|[3-6]\\d{3}|7[01]\\d{2}|720\\d))\\d{10}$")) {
            return CardBrand.MASTERCARD;
        }
        if (pan.matches("^3[47]\\d{13}$")) {
            return CardBrand.AMERICAN_EXPRESS;
        }
        if (pan.matches("^(60|65|8[1-9])\\d{14}$")) {
            return CardBrand.RUPAY;
        }
        if (pan.matches("^(35\\d{14})$")) {
            return CardBrand.JCB;
        }
        if (pan.matches("^62\\d{14,17}$")) {
            return CardBrand.UNIONPAY;
        }

        if (pan.matches("^(30[0-5]\\d{11}|36\\d{12}|38\\d{12})$")) {
            return CardBrand.DINERS_CLUB;
        }

        if (pan.matches("^(6011\\d{12}|65\\d{14})$")) {
            return CardBrand.DISCOVER;
        }
        throw new IllegalArgumentException("Unsupported card brand");
    }
}
