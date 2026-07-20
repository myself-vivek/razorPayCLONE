package com.projectsByVivek.razorPayM.paymentService.dto.request;

import com.projectsByVivek.razorPayM.common.entity.Money;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Map;

public record CreateOrderRequest(

        @NotNull(message = "Amount needed")
        Money amount,

        @Size(max = 155)
        String receipt,  // order id

        Map<String,Object> notes,

        LocalDateTime expiresAt

) {
}
