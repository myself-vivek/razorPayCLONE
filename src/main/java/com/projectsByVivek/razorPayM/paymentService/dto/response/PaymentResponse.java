package com.projectsByVivek.razorPayM.paymentService.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.projectsByVivek.razorPayM.common.entity.Money;
import com.projectsByVivek.razorPayM.common.enums.PaymentMethod;
import com.projectsByVivek.razorPayM.common.enums.PaymentStatus;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PaymentResponse(
        UUID id,
        UUID orderId,
        UUID merchantId,
        Money amount,
        PaymentStatus paymentStatus,
        PaymentMethod paymentMethod,
        Map<String,Object> methodDetails,
        String errorCode,
        String errorDescription,
        LocalDateTime captureAt,
        LocalDateTime createdAt
    ) {
}
