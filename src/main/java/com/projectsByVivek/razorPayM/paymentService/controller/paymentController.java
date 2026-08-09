package com.projectsByVivek.razorPayM.paymentService.controller;

import com.projectsByVivek.razorPayM.paymentService.dto.request.PaymentInitRequest;
import com.projectsByVivek.razorPayM.paymentService.dto.response.PaymentResponse;
import com.projectsByVivek.razorPayM.paymentService.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
public class paymentController {

    private final PaymentService paymentService;

    UUID dummyMerchantId = UUID.fromString("d24ddf82-9550-493b-9172-a94b77cf0f75"); // TODO

    @PostMapping
    public ResponseEntity<PaymentResponse> initiate(@Valid @RequestBody PaymentInitRequest request){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.initiate(dummyMerchantId,request));
    }
    @PostMapping("/{paymentId}/capture")
    public ResponseEntity<PaymentResponse> capture(@PathVariable UUID paymentId){
        return ResponseEntity.ok(paymentService.capture(dummyMerchantId,paymentId));
    }
}
