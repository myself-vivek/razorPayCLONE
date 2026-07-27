package com.projectsByVivek.razorPayM.paymentService.gateway.adapters;

import com.projectsByVivek.razorPayM.paymentService.gateway.PaymentAdapter;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentRequest;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentResult;

public class CardPaymentAdapter implements PaymentAdapter {

    @Override
    public PaymentResult initiate(PaymentRequest request) {
        return null;
    }
}
