package com.projectsByVivek.razorPayM.paymentService.dto.request;

import com.projectsByVivek.razorPayM.common.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record PaymentInitRequest(

        @NotNull(message = "Order Id cannot be null")
        UUID orderId,

        @NotNull(message = "Payment Method cannot be null")
        PaymentMethod method,

        Map<String,Object> methodDetails
) {
}
