package com.projectsByVivek.razorPayM.paymentService.processor.strategy;

import com.projectsByVivek.razorPayM.paymentService.processor.PaymentProcessor;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcesserResponse;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcessorRequest;

public class NetBankingPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcesserResponse charge(PaymentProcessorRequest request) {
        return null;
    }
}
