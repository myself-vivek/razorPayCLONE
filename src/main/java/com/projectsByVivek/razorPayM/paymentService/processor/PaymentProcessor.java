package com.projectsByVivek.razorPayM.paymentService.processor;

import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcesserResponse;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcessorRequest;

public interface PaymentProcessor {
    PaymentProcesserResponse charge(PaymentProcessorRequest request);
}
