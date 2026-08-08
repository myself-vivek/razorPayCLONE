package com.projectsByVivek.razorPayM.paymentService.service;

import com.projectsByVivek.razorPayM.paymentService.dto.request.PaymentInitRequest;
import com.projectsByVivek.razorPayM.paymentService.dto.response.PaymentResponse;

import java.util.UUID;

public interface PaymentService {
    PaymentResponse initiate(UUID merchantId, PaymentInitRequest request);
    PaymentResponse capture(UUID merchantId, UUID paymentId);
    void resolveAuthorization(UUID id, boolean approve, String bankRef, String errorCode,String errorDescription);
}
