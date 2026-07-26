package com.projectsByVivek.razorPayM.paymentService.gateway;

import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentRequest;

public interface PaymentAdapter {
    void initiate(PaymentRequest request);
}
