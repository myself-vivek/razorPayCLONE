package com.projectsByVivek.razorPayM.paymentService.api;

import com.projectsByVivek.razorPayM.paymentService.entity.Payment;

import java.util.List;
import java.util.UUID;

public interface PaymentLookupService {

    List<Payment> findUnsettledCapturedPayments(UUID merchantId);
}

