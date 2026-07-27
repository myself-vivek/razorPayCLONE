package com.projectsByVivek.razorPayM.paymentService.processor.dto;


import com.projectsByVivek.razorPayM.common.entity.Money;
import com.projectsByVivek.razorPayM.common.enums.PaymentMethod;

import java.util.Map;

public record PaymentProcessorRequest (
        PaymentMethod method,
        Money amount,
        String pan,
        String expiry,
        Map<String,Object> methodDetails
){
}
