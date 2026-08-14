package com.projectsByVivek.razorPayM.vaultService.controller;

import com.projectsByVivek.razorPayM.merchantService.security.MerchantContext;
import com.projectsByVivek.razorPayM.vaultService.dto.request.TokenizeRequest;
import com.projectsByVivek.razorPayM.vaultService.dto.response.TokenizeResponse;
import com.projectsByVivek.razorPayM.vaultService.service.VaultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/vault")
@RequiredArgsConstructor
public class VaultController {


    private final VaultService vaultService;
    private final MerchantContext merchantContext;

    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeResponse> tokenize (@Valid @RequestBody TokenizeRequest tokenizeRequest){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vaultService.tokenize(tokenizeRequest, merchantContext.getMerchantId()));
    }
}
